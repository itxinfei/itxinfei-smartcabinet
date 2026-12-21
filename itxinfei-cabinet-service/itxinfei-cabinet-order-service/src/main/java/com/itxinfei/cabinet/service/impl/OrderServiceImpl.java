package com.itxinfei.cabinet.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.itxinfei.cabinet.common.VMSystem;
import com.itxinfei.cabinet.conf.OrderConfig;
import com.itxinfei.cabinet.config.TopicConfig;
import com.itxinfei.cabinet.contract.VendoutReq;
import com.itxinfei.cabinet.contract.VendoutReqData;
import com.itxinfei.cabinet.contract.VendoutResp;
import com.itxinfei.cabinet.contract.server.OrderCheck;
import com.itxinfei.cabinet.dao.OrderDao;
import com.itxinfei.cabinet.emq.MqttProducer;
import com.itxinfei.cabinet.entity.OrderEntity;
import com.itxinfei.cabinet.feignService.UserService;
import com.itxinfei.cabinet.feignService.VMService;
import com.itxinfei.cabinet.http.viewModel.CreateOrderReq;
import com.itxinfei.cabinet.http.viewModel.OrderResp;
import com.itxinfei.cabinet.service.OrderCollectService;
import com.itxinfei.cabinet.service.OrderService;
import com.itxinfei.cabinet.utils.JsonUtil;
import com.itxinfei.cabinet.viewmodel.*;
import lombok.extern.slf4j.Slf4j;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.json.JsonData;
import co.elastic.clients.util.NamedValue;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class OrderServiceImpl extends ServiceImpl<OrderDao,OrderEntity> implements OrderService{
private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(OrderServiceImpl.class);

    @Autowired
    private MqttProducer mqttProducer;


    @Autowired
    private OrderCollectService orderCollectService;
    @Autowired
    private VMService vmService;
    @Autowired
    private UserService userService;


    @Autowired
    private ElasticsearchClient esClient;

/*

    @Override
    public OrderResp createOrder(CreateOrderReq req) {
//        VendingMachineViewModel vendingMachineViewModel = vmService.getCompanyId(req.getInnerCode()).getData();
        OrderEntity orderEntity = new OrderEntity();
        orderEntity.setOrderNo(req.getOrderNo());
        orderEntity.setAmount(req.getAmount());
        orderEntity.setInnerCode(req.getInnerCode());
//        orderEntity.setAreaId(vendingMachineViewModel.getAreaId());
        orderEntity.setSkuId(req.getSkuId());
        orderEntity.setSkuName(vmService.getSkuById(req.getSkuId()).getSkuName());
        orderEntity.setPrice(req.getPrice());
        orderEntity.setThirdNo(req.getThirdNO());
        orderEntity.setPayStatus(0);
        orderEntity.setStatus(0);
        orderEntity.setPayType(req.getPayType());

        this.save(orderEntity);

        OrderResp resp = new OrderResp();
        resp.setAmount(req.getAmount());
        resp.setInnerCode(req.getInnerCode());
        resp.setOrderNo(req.getOrderNo());
        resp.setPrice(req.getPrice());
        resp.setSkuId(req.getSkuId());
        resp.setThirdNO(req.getThirdNO());

        return resp;
    }
*/


    @Override
    public OrderEntity createOrder(CreateOrder createOrder) {
        VendingMachineViewModel vm = vmService.getVMInfo(createOrder.getInnerCode());
        SkuViewModel sku = vmService.getSku(createOrder.getInnerCode(),createOrder.getSkuId());
        OrderEntity orderEntity = new OrderEntity();
        orderEntity.setAddr(vm.getNodeAddr());
        orderEntity.setNodeId(vm.getNodeId());
        orderEntity.setNodeName(vm.getNodeName());
        orderEntity.setSkuId(sku.getSkuId());
        orderEntity.setSkuName(sku.getSkuName());
        orderEntity.setAmount(sku.getRealPrice());
        orderEntity.setClassId(sku.getClassId());
        orderEntity.setPrice(sku.getPrice());
        orderEntity.setBusinessId(vm.getBusinessId());
        orderEntity.setBusinessName(vm.getBusinessName());
        orderEntity.setInnerCode(createOrder.getInnerCode());
        orderEntity.setOpenId(createOrder.getOpenId());
        orderEntity.setPayStatus(VMSystem.PAY_STATUS_NOPAY);
        orderEntity.setRegionId(vm.getRegionId());
        orderEntity.setRegionName(vm.getRegionName());
        //orderEntity.setOrderNo(createOrder.getInnerCode()+createOrder.getSkuId()+System.nanoTime());
        orderEntity.setOrderNo(createOrder.getInnerCode()+System.nanoTime());
        //微信支付
        orderEntity.setPayType(createOrder.getPayType());

        orderEntity.setStatus(VMSystem.ORDER_STATUS_CREATE);
        orderEntity.setOwnerId(vm.getOwnerId());

        //合作商分成计算

        PartnerViewModel partner = userService.getPartner(vm.getOwnerId()); //获取合作商
        BigDecimal price = new BigDecimal(sku.getRealPrice());//价格
        BigDecimal bill = price.multiply(new BigDecimal(partner.getRatio())).divide(new BigDecimal(100), 0, RoundingMode.HALF_UP);
        orderEntity.setBill(bill.intValue());//分成金额

        this.save(orderEntity);

        //将订单放到延迟队列中，10分钟后检查支付状态！！！！！！！！！！！！！！！！！！
        OrderCheck orderCheck = new OrderCheck();
        orderCheck.setOrderNo(orderEntity.getOrderNo());
        try {
            mqttProducer.send("$delayed/60/"+OrderConfig.ORDER_DELAY_CHECK_TOPIC,2,orderCheck);
        } catch (JsonProcessingException e) {
            log.error("send to emq error",e);
        }

        return orderEntity;
    }


    @Override
    public boolean vendoutResult(VendoutResp vendoutResp) {
        OrderEntity orderEntity = new OrderEntity();
        orderEntity.setOrderNo(vendoutResp.getVendoutResult().getOrderNo());
        UpdateWrapper<OrderEntity> uw = new UpdateWrapper<>();
        LambdaUpdateWrapper<OrderEntity> lambdaUpdateWrapper = uw.lambda();
        lambdaUpdateWrapper.set(OrderEntity::getPayStatus,1);
        if(vendoutResp.getVendoutResult().isSuccess()){
            lambdaUpdateWrapper.set(OrderEntity::getStatus,VMSystem.ORDER_STATUS_VENDOUT_SUCCESS);
        }else {
            lambdaUpdateWrapper.set(OrderEntity::getStatus,VMSystem.ORDER_STATUS_VENDOUT_FAIL);
        }
        lambdaUpdateWrapper.eq(OrderEntity::getOrderNo,vendoutResp.getVendoutResult().getOrderNo());

        return this.update(lambdaUpdateWrapper);
    }


    @Override
    public boolean payComplete(String orderNo) {
        sendVendout(orderNo);
        return true;
    }


    @Override
    public OrderEntity getByOrderNo(String orderNo) {
        QueryWrapper<OrderEntity> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(OrderEntity::getOrderNo,orderNo);

        return this.getOne(qw);
    }

    @Override
    public Boolean cancel(String orderNo) {
        var order = this.getByOrderNo(orderNo);
        if(order.getStatus() > VMSystem.ORDER_STATUS_CREATE)
            return true;

        order.setStatus(VMSystem.ORDER_STATUS_INVALID);
        order.setCancelDesc("用户取消");

        return true;
    }

    @Override
    public Pager<OrderViewModel> search(Integer pageIndex, Integer pageSize, String orderNo, String openId, String startDate, String endDate) {

        //1.封装查询条件

        var bool = new co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery.Builder();
        //订单号查询
        if(!Strings.isNullOrEmpty(orderNo)){
            bool.must( m -> m.term( t -> t.field("order_no").value(orderNo) ) );
        }
        //根据openId查询
        if(!Strings.isNullOrEmpty(openId)){
            bool.must( m -> m.term( t -> t.field("open_id").value(openId) ) );
        }
        //时间范围查询
        if(!Strings.isNullOrEmpty( startDate ) &&  !Strings.isNullOrEmpty(endDate) ){
            bool.must( rangeQuery("update_time", startDate, endDate) );
        }

        //2.封装查询结果

        try {
            SearchResponse<Map> searchResponse = esClient.search( s -> s
                            .index("order")
                            .query( q -> q.bool( bool.build() ) )
                            .from((pageIndex-1)* pageSize)
                            .size(pageSize)
                            .trackTotalHits( t -> t.enabled(true) ),
                    Map.class);

            List<OrderViewModel> orderList=Lists.newArrayList();

            for(var hit:searchResponse.hits().hits()){

                JsonNode jsonNode = JsonUtil.getTreeNode( JsonUtil.serialize( hit.source() ) );
                OrderViewModel order=new OrderViewModel();
                order.setId(jsonNode.findPath("id").asLong());
                order.setStatus(jsonNode.findPath("status").asInt());
                order.setBill(jsonNode.findPath("bill").asInt());
                order.setOwnerId(jsonNode.findPath("owner_id").asInt());
                order.setPayType(jsonNode.findPath("pay_type").asText());
                order.setOrderNo(jsonNode.findPath("order_no").asText());
                order.setInnerCode(jsonNode.findPath("inner_code").asText());
                order.setSkuName(jsonNode.findPath("sku_name").asText());
                order.setSkuId(jsonNode.findPath("sku_id").asLong());
                order.setPayStatus(jsonNode.findPath("pay_status").asInt());
                order.setBusinessName(jsonNode.findPath("business_name").asText());
                order.setBusinessId(jsonNode.findPath("business_id").asInt());
                order.setRegionId(jsonNode.findPath("region_id").asLong());
                order.setRegionName(jsonNode.findPath("region_name").asText());
                order.setPrice(jsonNode.findPath("price").asInt());
                order.setAmount(jsonNode.findPath("amount").asInt());
                order.setAddr(jsonNode.findPath("addr").asText());
                order.setOpenId(jsonNode.findPath("open_id").asText());

                order.setCreateTime(  LocalDateTime.parse( jsonNode.findPath("create_time").asText(),DateTimeFormatter.ISO_DATE_TIME ) );
                order.setUpdateTime(  LocalDateTime.parse( jsonNode.findPath("update_time").asText(),DateTimeFormatter.ISO_DATE_TIME ));

                orderList.add(order);
            }

            Pager<OrderViewModel> pager=new Pager<>();
            pager.setCurrentPageRecords(orderList);
            pager.setTotalCount( searchResponse.hits().total() == null ? 0L : searchResponse.hits().total().value() );
            pager.setPageSize( searchResponse.hits().hits().size() );
            pager.setPageIndex(pageIndex);
            return  pager;

        } catch (Exception e) {
            log.error("for", e);
            return Pager.buildEmpty();

        }

    }

    @Override
    public List<Long> getTop10Sku(Integer businessId) {

        //查询条件  最近三个月
        String from = LocalDateTime.now().plusMonths(-3).format( DateTimeFormatter.ISO_DATE_TIME  );
        String to   = LocalDateTime.now().format( DateTimeFormatter.ISO_DATE_TIME  );

        try {
            var resp = esClient.search( s -> s
                            .index("order")
                            .query( q -> q.bool( b -> b
                                    .must( rangeQuery("update_time", from, to) )
                                    //商圈
                                    .must( m -> m.term( t -> t.field("business_id").value(businessId) ) ) ))
                            //按 sku_id 聚合，取命中数前 10
                            .aggregations("sku", a -> a.terms(t -> t.field("sku_id")
                                    .size(10)
                                    .order(List.of(NamedValue.of("_count", SortOrder.Desc)))))
                            .size(0),
                    Map.class);

            Aggregate aggregate = resp.aggregations().get("sku");
            if(aggregate == null) return Lists.newArrayList();

            //sku_id 为数值字段时返回 lterms，字符串字段时返回 sterms，两者桶类型不同，分别取 key
            List<Long> keys = new ArrayList<>();
            if(aggregate.isLterms()){
                aggregate.lterms().buckets().array().forEach( b -> keys.add( b.key() ) );
            }else if(aggregate.isSterms()){
                aggregate.sterms().buckets().array().forEach( b -> keys.add( Long.valueOf( b.key().stringValue() ) ) );
            }
            return keys;

        } catch (Exception e) {
            log.error("getTop10Sku", e);
            return Lists.newArrayList();
        }
    }


    /**
     * 获取特定合作商时间范围之内的收入合计
     * @param partnerId
     * @param start
     * @param end
     * @return
     */
    @Override
    public Long getAmount(Integer partnerId, String innerCode,LocalDateTime start, LocalDateTime end){
        String field = (partnerId != null && partnerId > 0) ? "bill" : "amount";

        try {
            var resp = esClient.search( s -> s
                            .index("order")
                            .query( q -> q.bool( b -> {
                                b.filter( rangeQuery("create_time",
                                        start.format(DateTimeFormatter.ISO_DATE_TIME),
                                        end.format(DateTimeFormatter.ISO_DATE_TIME)) );
                                if(partnerId != null && partnerId > 0){
                                    //搜索特定合作商
                                    b.filter(f -> f.term(t -> t.field("owner_id").value(partnerId)));
                                }
                                if(!Strings.isNullOrEmpty(innerCode)){
                                    b.filter(f -> f.term(t -> t.field("inner_code").value(innerCode)));
                                }
                                //只对支付成功的订单做统计
                                b.filter(f -> f.term(t -> t.field("pay_status").value(VMSystem.PAY_STATUS_PAYED)));
                                return b;
                            }))
                            .size(0)
                            .aggregations("sum", a -> a.sum(su -> su.field(field))),
                    Map.class);

            Aggregate aggregate = resp.aggregations().get("sum");
            if(aggregate == null || !aggregate.isSum()) return 0L;
            return (long)(double) aggregate.sum().value();

        } catch (Exception e) {
            log.error("检索订单失败",e);
            return 0L;
        }

    }


    /**
     * 出货
     * @param orderNo
     */
    private void sendVendout(String orderNo){
        OrderEntity orderEntity = this.getByOrderNo(orderNo);

        VendoutReqData reqData = new VendoutReqData();
        reqData.setOrderNo(orderNo);
        reqData.setPayPrice(orderEntity.getAmount());
        reqData.setPayType(Integer.parseInt(orderEntity.getPayType()));
        reqData.setSkuId(orderEntity.getSkuId());
        reqData.setTimeout(60);
        reqData.setRequestTime(LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME));

        VendoutReq req = new VendoutReq();
        req.setVendoutData(reqData);
        req.setSn(System.nanoTime());
        req.setInnerCode(orderEntity.getInnerCode());
        req.setNeedResp(true);
        //向售货机发送出货请求
        try {
            mqttProducer.send(TopicConfig.getVendoutTopic(orderEntity.getInnerCode()),2,req);
        } catch (JsonProcessingException e) {
            log.error("send vendout req error.",e);
        }
    }

    /**
     * ES 9.x range 查询构造（替代原 QueryBuilders.rangeQuery）
     *
     * @param field    字段名
     * @param gte      起始值（含）
     * @param lte      结束值（含）
     */
    private static Query rangeQuery(String field, Object gte, Object lte) {
        return Query.of(q -> q.range(r -> r.untyped(u ->
                u.field(field).gte(JsonData.of(gte)).lte(JsonData.of(lte)))));
    }


}
