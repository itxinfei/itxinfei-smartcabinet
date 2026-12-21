package com.itxinfei.cabinet.service.impl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itxinfei.cabinet.common.VMSystem;
import com.itxinfei.cabinet.entity.OrderCollectEntity;
import com.itxinfei.cabinet.service.OrderCollectService;
import com.itxinfei.cabinet.service.OrderService;
import com.itxinfei.cabinet.service.ReportService;
import com.itxinfei.cabinet.viewmodel.BarCharCollect;
import com.itxinfei.cabinet.viewmodel.Pager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch._types.aggregations.MultiBucketBase;
import co.elastic.clients.json.JsonData;
import co.elastic.clients.util.NamedValue;
import com.google.common.base.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service
@Slf4j
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {
private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ReportServiceImpl.class);

    private final OrderCollectService orderCollectService;
    private final OrderService orderService;
    private final ElasticsearchClient esClient;

    @Override
    public Pager<OrderCollectEntity> getPartnerCollect(Long pageIndex, Long pageSize, String name, LocalDate start, LocalDate end) {
        Page<OrderCollectEntity> page=new Page<>(pageIndex,pageSize);
        var qw=new QueryWrapper<OrderCollectEntity>();

        qw.select( "IFNULL( sum( order_count ),0) as order_count" ,
                "IFNULL( sum( total_bill ),0) as total_bill",
                "IFNULL( sum( order_total_money ),0) as order_total_money  " ,
                "IFNULL( min(ratio),0) as ratio ",
                "owner_name","date" );

        if(!Strings.isNullOrEmpty(name) ){
            qw.lambda().like(OrderCollectEntity::getOwnerName,name );
        }

        qw.lambda()
                .ge(OrderCollectEntity::getDate,start)
                .le(OrderCollectEntity::getDate,end)
                .groupBy( OrderCollectEntity::getOwnerName,OrderCollectEntity::getDate )
                .orderByDesc( OrderCollectEntity::getDate );


        return Pager.build( orderCollectService.page(page, qw) );
    }

    @Override
    public List<OrderCollectEntity> getTop12(Integer partnerId) {

        var qw=new LambdaQueryWrapper<OrderCollectEntity>();

        qw.select( OrderCollectEntity::getDate,  OrderCollectEntity::getNodeName,
                OrderCollectEntity::getOrderCount ,OrderCollectEntity::getTotalBill)
                .eq(OrderCollectEntity::getOwnerId,partnerId)
                .orderByDesc( OrderCollectEntity::getDate )
                .last("limit 12");
        return orderCollectService.list(qw);
    }

    @Override
    public Pager<OrderCollectEntity> search(Long pageIndex, Long pageSize, Integer partnerId, String nodeName, LocalDate start, LocalDate end) {
        var qw=new LambdaQueryWrapper<OrderCollectEntity>();

        qw.select( OrderCollectEntity::getDate,  OrderCollectEntity::getNodeName,
                OrderCollectEntity::getOrderCount ,OrderCollectEntity::getTotalBill)
                .eq(OrderCollectEntity::getOwnerId,partnerId);

        if(!Strings.isNullOrEmpty(nodeName)){
            qw.like( OrderCollectEntity::getNodeName ,nodeName);
        }
        if( start!=null && end!=null){
            qw.ge(OrderCollectEntity::getDate,start  )
                    .le(OrderCollectEntity::getDate,end);
        }
        qw.orderByDesc( OrderCollectEntity::getDate );

        Page<OrderCollectEntity> page=new Page<>(pageIndex,pageSize);
        return Pager.build( orderCollectService.page(page, qw) );
    }

    @Override
    public List<OrderCollectEntity> getList(Integer partnerId, String nodeName, LocalDate start, LocalDate end) {

        var qw=new LambdaQueryWrapper<OrderCollectEntity>();

        qw.select( OrderCollectEntity::getDate,  OrderCollectEntity::getNodeName,
                OrderCollectEntity::getOrderCount ,OrderCollectEntity::getTotalBill)
                .eq(OrderCollectEntity::getOwnerId,partnerId);

        if(!Strings.isNullOrEmpty(nodeName)){
            qw.like( OrderCollectEntity::getNodeName ,nodeName);
        }
        if( start!=null && end!=null){
            qw.ge(OrderCollectEntity::getDate,start  )
                    .le(OrderCollectEntity::getDate,end);
        }
        qw.orderByDesc( OrderCollectEntity::getDate );

        return orderCollectService.list(qw);
    }

    @Override
    public BarCharCollect getCollect(Integer partnerId, LocalDate start, LocalDate end) {

        var qw=new QueryWrapper<OrderCollectEntity>();
        qw.select(" IFNULL( sum(total_bill),0) as total_bill" ,"date" )
                .lambda()
                .ge(OrderCollectEntity::getDate ,start)
                .le(OrderCollectEntity::getDate,end)
                .eq(OrderCollectEntity::getOwnerId,partnerId)
                .groupBy(OrderCollectEntity::getDate);

        var mapCollect = orderCollectService.list(qw).stream()
                .collect(Collectors.toMap(OrderCollectEntity::getDate, OrderCollectEntity::getTotalBill));

        var result=new BarCharCollect();

        start.datesUntil( end.plusDays(1), Period.ofDays(1))
                .forEach( date->{
                    result.getXAxis().add( date.format(DateTimeFormatter.ISO_LOCAL_DATE) );
                    if( mapCollect.containsKey(date ) ){
                        result.getSeries().add( mapCollect.get(date) );
                    }else{
                        result.getSeries().add(0);
                    }
                } );

        return result;
    }

    @Override
    public BarCharCollect getAmountCollect(Integer collectType, LocalDate start, LocalDate end) {

        var groupColumn=  collectType==2?"MONTH(date)":"date";

        var dateColumn=  collectType==2?"min(date) as date":"date";

        var formatter=  collectType==2?DateTimeFormatter.ofPattern("yyyy-MM"):DateTimeFormatter.ISO_LOCAL_DATE;

        var period = collectType==2?Period.ofMonths(1):Period.ofDays(1);

        var qw=new QueryWrapper<OrderCollectEntity>();

        qw.select("IFNULL(sum(order_total_money),0) as order_total_money",dateColumn)
                .groupBy(groupColumn)
                .lambda()
                .ge( OrderCollectEntity::getDate,start )
                .le( OrderCollectEntity::getDate,end)
                .orderByAsc( OrderCollectEntity::getDate );

        var mapCollect=  orderCollectService.list( qw )
                .stream().collect( Collectors.toMap( o-> o.getDate().format( formatter ) ,OrderCollectEntity::getOrderTotalMoney  ) );
        var result=new BarCharCollect() ;

        start.datesUntil( end.plusDays(1), period)
                .forEach( date->{
                    String key= date.format( formatter );
                    result.getXAxis().add( key );
                    if( mapCollect.containsKey(key)){
                        result.getSeries().add( mapCollect.get(key) );
                    }else{
                        result.getSeries().add(0 );
                    }
                } );
        return result;
    }

    @Override
    public BarCharCollect getCollectByRegion(LocalDate start, LocalDate end) {

        var result=new BarCharCollect();
        try {
            var resp = esClient.search( s -> s
                            .index("order")
                            .query( q -> q.bool( b -> b
                                    .filter( rangeQuery("create_time",
                                            start.format(DateTimeFormatter.ISO_LOCAL_DATE),
                                            end.format(DateTimeFormatter.ISO_LOCAL_DATE)) )
                                    .filter( f -> f.term(t -> t.field("pay_status").value(VMSystem.PAY_STATUS_PAYED)) ) ))
                            .size(0)//不需要查询具体的数据
                            //按区域聚合，取金额合计前 30；子聚合挂在 Aggregation 容器上（terms(...) 返回 ContainerBuilder）
                            .aggregations("region", a -> {
                                var regionAgg = a.terms(t -> t.field("region_name")
                                        .size(30)
                                        .order(List.of(NamedValue.of("amount_sum", SortOrder.Desc))));
                                return regionAgg.aggregations("amount_sum",
                                        sa -> sa.sum(sm -> sm.field("amount")));
                            }),
                    Map.class);

            Aggregate aggregate = resp.aggregations().get("region");
            if(aggregate == null) return result;

            //region_name 为字符串字段时返回 sterms，数值字段时返回 lterms，两者桶类型不同，分别取 key
            record RegionAmount(String region, double amount) {}
            List<RegionAmount> rows = new java.util.ArrayList<>();
            if(aggregate.isLterms()){
                aggregate.lterms().buckets().array()
                        .forEach( b -> rows.add( new RegionAmount( b.keyAsString(), sumValue(b) ) ) );
            }else if(aggregate.isSterms()){
                aggregate.sterms().buckets().array()
                        .forEach( b -> rows.add( new RegionAmount( b.key().stringValue(), sumValue(b) ) ) );
            }
            if(rows.isEmpty()) return  result;

            //柱状图数据封装
            rows.forEach( r->{
                result.getXAxis().add( r.region() );
                result.getSeries().add( Double.valueOf( r.amount() ).intValue() );
            } );


        } catch (Exception e) {
            log.error("getCollectByRegion", e);
            log.error("根据区域汇总数据出错",e);
        }

        return result;
    }

    /**
     * 取桶内 amount_sum 子聚合值，缺失按 0 处理
     */
    private static double sumValue(MultiBucketBase bucket) {
        Aggregate sumAgg = bucket.aggregations().get("amount_sum");
        return (sumAgg != null && sumAgg.isSum()) ? sumAgg.sum().value() : 0d;
    }

    /**
     * ES 9.x range 查询构造（替代原 QueryBuilders.rangeQuery）
     */
    private static co.elastic.clients.elasticsearch._types.query_dsl.Query rangeQuery(String field, Object gte, Object lte) {
        return co.elastic.clients.elasticsearch._types.query_dsl.Query.of(q ->
                q.range(r -> r.untyped(u ->
                        u.field(field).gte(JsonData.of(gte)).lte(JsonData.of(lte)))));
    }


}
