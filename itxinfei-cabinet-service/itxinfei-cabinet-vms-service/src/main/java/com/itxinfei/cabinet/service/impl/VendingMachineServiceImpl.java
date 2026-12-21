package com.itxinfei.cabinet.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.itxinfei.cabinet.common.VMSystem;
import com.itxinfei.cabinet.config.TopicConfig;
import com.itxinfei.cabinet.contract.*;
import com.itxinfei.cabinet.dao.VendingMachineDao;
import com.itxinfei.cabinet.emq.MqttProducer;
import com.itxinfei.cabinet.entity.*;
import com.itxinfei.cabinet.exception.LogicException;
import com.itxinfei.cabinet.feignService.UserService;
import com.itxinfei.cabinet.http.viewModel.CreateVMReq;
import com.itxinfei.cabinet.service.*;
import com.itxinfei.cabinet.utils.JsonUtil;
import com.itxinfei.cabinet.viewmodel.*;
import com.xxl.job.core.context.XxlJobHelper;
import lombok.extern.slf4j.Slf4j;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.DistanceUnit;
import co.elastic.clients.elasticsearch._types.GeoDistanceType;
import co.elastic.clients.elasticsearch._types.GeoLocation;
import co.elastic.clients.elasticsearch._types.SortMode;
import co.elastic.clients.elasticsearch._types.SortOrder;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Slf4j
public class VendingMachineServiceImpl extends ServiceImpl<VendingMachineDao,VendingMachineEntity> implements VendingMachineService{
private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(VendingMachineServiceImpl.class);


    @Autowired
    private VendoutRunningService vendoutRunningService;

    @Autowired
    private NodeService nodeService;

    @Autowired
    private VmCfgVersionService versionService;

    @Autowired
    private UserService userService;

    @Autowired
    private SkuService skuService;

    @Autowired
    private ChannelService channelService;

    @Autowired
    private VmTypeService vmTypeService;

    @Autowired
    private RedisTemplate<String,Object> redisTemplate;

    @Autowired
    private MqttProducer mqttProducer;

//    @Autowired
//    private Sender sender;

    @Autowired
    private ElasticsearchClient eslClient;


    @Override
    public VendingMachineEntity findByInnerCode(String innerCode) {
        LambdaQueryWrapper<VendingMachineEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(VendingMachineEntity::getInnerCode,innerCode);

        return this.getOne(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = {Exception.class})
    public boolean add(CreateVMReq vendingMachine) {
        VendingMachineEntity vendingMachineEntity = new VendingMachineEntity();
        vendingMachineEntity.setInnerCode("");
        vendingMachineEntity.setNodeId(Long.valueOf(vendingMachine.getNodeId()));
        vendingMachineEntity.setVmType(vendingMachine.getVmType());
        NodeEntity nodeEntity = nodeService.getById(vendingMachine.getNodeId());
        if(nodeEntity == null){
            throw new LogicException("所选点位不存在");
        }
        String cityCode = nodeEntity.getArea().getCityCode();
        vendingMachineEntity.setAreaId(nodeEntity.getArea().getId());
        vendingMachineEntity.setBusinessId(nodeEntity.getBusinessId());
        vendingMachineEntity.setRegionId(nodeEntity.getRegionId());

        vendingMachineEntity.setCityCode(cityCode);
        vendingMachineEntity.setCreateUserId(Long.valueOf(vendingMachine.getCreateUserId()));
        vendingMachineEntity.setOwnerId(nodeEntity.getOwnerId());
        vendingMachineEntity.setOwnerName(nodeEntity.getOwnerName());


        //调用用户服务获取创建者姓名
        vendingMachineEntity.setCreateUserName(userService.getUser(vendingMachine.getCreateUserId()).getUserName());
        this.save(vendingMachineEntity);

        //设置售货机的innerCode
        UpdateWrapper<VendingMachineEntity> uw = new UpdateWrapper<>();
        String innerCode = generateInnerCode(vendingMachineEntity.getNodeId());
        uw.lambda()
                .set(VendingMachineEntity::getInnerCode,innerCode)
                .eq(VendingMachineEntity::getId,vendingMachineEntity.getId());
        this.update(uw);

        vendingMachineEntity.setInnerCode(innerCode);
        vendingMachineEntity.setClientId(generateClientId(innerCode));
        //创建货道数据
        createChannel(vendingMachineEntity);

        //创建版本数据
        versionService.initVersionCfg(vendingMachineEntity.getId(),innerCode);

        return true;
    }

    @Override
    public boolean update(Long id, Long nodeId) {
        VendingMachineEntity vm = this.getById(id);
        if(vm.getVmStatus() == VMSystem.VM_STATUS_RUNNING)
            throw new LogicException("改设备正在运营");
        NodeEntity nodeEntity = nodeService.getById(nodeId);
        vm.setNodeId(nodeId);
        vm.setRegionId(nodeEntity.getRegionId());
        vm.setBusinessId(nodeEntity.getBusinessId());
        vm.setOwnerName(nodeEntity.getOwnerName());
        vm.setOwnerId(nodeEntity.getOwnerId());

        return this.updateById(vm);
    }

    @Override
    public List<ChannelEntity> getAllChannel(String innerCode) {
        return channelService.getChannelesByInnerCode(innerCode);
    }


    @Override
    public List<SkuViewModel> getSkuList(String innerCode) {

        //货道查询
        List<ChannelEntity> channelList = this.getAllChannel(innerCode)
                .stream()
                .filter(c->c.getSkuId() > 0 && c.getSku() != null)
                .collect(Collectors.toList());

        //获取商品库存余量

        Map<SkuEntity, Integer> skuMap = channelList.stream().collect(Collectors.groupingBy(ChannelEntity::getSku, Collectors.summingInt(ChannelEntity::getCurrentCapacity)));

        //商品价格表  map   key  商品id
        Map<Long, IntSummaryStatistics> skuPrice =
                channelList.stream().collect(Collectors.groupingBy(ChannelEntity::getSkuId, Collectors.summarizingInt(ChannelEntity::getPrice)));

        return skuMap.entrySet().stream().map( entry->{
            SkuEntity sku = entry.getKey();
            sku.setRealPrice( skuPrice.get(sku.getSkuId()).getMin() );//真实价格
            SkuViewModel skuViewModel=new SkuViewModel();
            BeanUtils.copyProperties( sku,skuViewModel );
            skuViewModel.setImage( sku.getSkuImage() );
            skuViewModel.setCapacity(entry.getValue());//库存数
            return  skuViewModel;
        } ).sorted(Comparator.comparing(SkuViewModel::getCapacity).reversed())
                .collect( Collectors.toList() );


/*
        //获取有商品的货道
        List<ChannelEntity> channelList = this.getAllChannel(innerCode)
                                                .stream()
                                                .filter(c->c.getSkuId() > 0 && c.getSku() != null)
                                                .collect(Collectors.toList());
        Map<Long,SkuEntity> skuMap = Maps.newHashMap();
        //将商品列表去重之后计算出最终售价返回
        channelList
                .forEach(c->{
                    SkuEntity sku = c.getSku();

                    sku.setRealPrice(channelService.getRealPrice(innerCode,c.getSkuId()));
                    if(!skuMap.containsKey(sku.getSkuId())) {
                        sku.setCapacity(c.getCurrentCapacity());//货道库存
                        skuMap.put(sku.getSkuId(), sku);
                    }else {
                        SkuEntity value = skuMap.get(sku.getSkuId());
                        value.setCapacity(value.getCapacity()+c.getCurrentCapacity());//库存累加
                        skuMap.put(sku.getSkuId(),value);
                    }
                });
        if(skuMap.values().size() <= 0) return Lists.newArrayList();

        return skuMap
                    .values()
                    .stream()
                    .map(s->{
                        SkuViewModel sku = new SkuViewModel();
                        sku.setCapacity(s.getCapacity());
                        sku.setDiscount(s.isDiscount());
                        sku.setImage(s.getSkuImage());
                        sku.setPrice(s.getPrice());
                        sku.setRealPrice(s.getRealPrice());
                        sku.setSkuId(s.getSkuId());
                        sku.setSkuName(s.getSkuName());
                        sku.setUnit(s.getUnit());
                        return sku;
                    })
                    .sorted(Comparator.comparing(SkuViewModel::getCapacity).reversed())
                    .collect(Collectors.toList());
*/
    }




    @Override
    public SkuEntity getSku(String innerCode, long skuId) {
        SkuEntity skuEntity = skuService.getById(skuId);
        skuEntity.setRealPrice(channelService.getRealPrice(innerCode,skuId));
        LambdaQueryWrapper<ChannelEntity> qw = new LambdaQueryWrapper<>();
        qw
                .eq(ChannelEntity::getSkuId,skuId)
                .eq(ChannelEntity::getInnerCode,innerCode);
        List<ChannelEntity> channelList = channelService.list(qw);
        int capacity = 0;
        if(channelList == null || channelList.size() <= 0)
            capacity = 0;
        else
            capacity = channelList
                    .stream()
                    .map(ChannelEntity::getCurrentCapacity)
                    .reduce(Integer::sum).get();
        skuEntity.setCapacity(capacity);

        return skuEntity;
    }

    @Override
    @Transactional(rollbackFor = {Exception.class})
    public boolean supply(SupplyCfg supply) {
        VendingMachineEntity vendingMachineEntity = this.findByInnerCode(supply.getInnerCode());
        vendingMachineEntity.setLastSupplyTime(LocalDateTime.now());
        this.updateById(vendingMachineEntity);
        List<ChannelEntity> channelList = channelService.getChannelesByInnerCode(supply.getInnerCode());
        supply.getSupplyData()
                .forEach(
                        c -> {
                            Optional<ChannelEntity> item =
                                    channelList.stream()
                                            .filter(channel -> channel.getChannelCode().equals(c.getChannelId()))
                                            .findFirst();
                            if (item.isPresent()) {
                                ChannelEntity channelEntity = item.get();
                                channelEntity.setCurrentCapacity(channelEntity.getCurrentCapacity() + c.getCapacity());
                                channelEntity.setLastSupplyTime(LocalDateTime.now());
                                channelService.supply(channelEntity);
                            }
                        });
        //更新补货版本号；
        versionService.updateSupplyVersion(supply.getInnerCode());
        notifyGoodsStatus(supply.getInnerCode(),false);

        return true;
    }

    @Override
    public boolean updateStatus(String innerCode, int status) {
        try{
            UpdateWrapper<VendingMachineEntity> uw = new UpdateWrapper<>();
            uw.lambda()
            .eq(VendingMachineEntity::getInnerCode,innerCode)
            .set(VendingMachineEntity::getVmStatus,status);
            this.update(uw);

        }catch (Exception ex){
            log.error("updateStatus error,innerCode is " + innerCode + " status is " + status,ex);
            return false;
        }
        return true;
    }

    @Override
    @Transactional
    public boolean vendOutResult(VendoutResp vendoutResp) {
        try{
            String key = "vmService.outResult." + vendoutResp.getVendoutResult().getOrderNo();

            //对结果做校验，防止重复上传(从redis校验)
            Object redisValue = redisTemplate.opsForValue().get(key);
            redisTemplate.delete(key);

            if(redisValue != null){
                log.info("出货重复上传");
                return false;
            }


            //存入出货流水数据
            VendoutRunningEntity vendoutRunningEntity = new VendoutRunningEntity();
            vendoutRunningEntity.setInnerCode(vendoutResp.getInnerCode());
            vendoutRunningEntity.setOrderNo(vendoutResp.getVendoutResult().getOrderNo());
            vendoutRunningEntity.setStatus(vendoutResp.getVendoutResult().isSuccess());
            vendoutRunningEntity.setPrice(vendoutResp.getVendoutResult().getPrice());
            vendoutRunningEntity.setSkuId(vendoutResp.getVendoutResult().getSkuId());
            vendoutRunningService.save(vendoutRunningEntity);


            //存入redis
            redisTemplate.opsForValue().set(key,key);
            redisTemplate.expire(key,7, TimeUnit.DAYS);

            //减货道库存
            ChannelEntity channel = channelService.getChannelInfo(vendoutResp.getInnerCode(),vendoutResp.getVendoutResult().getChannelId());
            int currentCapacity = channel.getCurrentCapacity() - 1;
            if(currentCapacity < 0) {
                log.info("缺货");
                notifyGoodsStatus(vendoutResp.getInnerCode(),true);

                return true;
            }

            channel.setCurrentCapacity(currentCapacity);
            channelService.updateById(channel);
        }catch (Exception e){
            log.error("update vendout result error.",e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();

            return false;
        }

        return true;
    }

    @Override
    public Pager<String> getAllInnerCodes(boolean isRunning, long pageIndex, long pageSize) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<VendingMachineEntity> page = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageIndex,pageSize);

        QueryWrapper<VendingMachineEntity> qw = new QueryWrapper<>();
        if(isRunning){
            qw.lambda()
                    .select(VendingMachineEntity::getInnerCode)
                    .eq(VendingMachineEntity::getVmStatus,1);
        }else {
            qw.lambda()
                    .select(VendingMachineEntity::getInnerCode)
                    .ne(VendingMachineEntity::getVmStatus,1);
        }
        this.page(page,qw);
        Pager<String> result = new Pager<>();
        result.setCurrentPageRecords(page.getRecords().stream().map(VendingMachineEntity::getInnerCode).collect(Collectors.toList()));
        result.setPageIndex(page.getCurrent());
        result.setPageSize(page.getSize());
        result.setTotalCount(page.getTotal());

        return result;
    }

    @Override
    public Pager<VendingMachineEntity> query(Long pageIndex, Long pageSize, Integer status,String innerCode) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<VendingMachineEntity> page = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageIndex,pageSize);
        LambdaQueryWrapper<VendingMachineEntity> queryWrapper = new LambdaQueryWrapper<>();
        if(status != null){
            queryWrapper.eq(VendingMachineEntity::getVmStatus,status);
        }
        if(!Strings.isNullOrEmpty(innerCode)){
            queryWrapper.likeLeft(VendingMachineEntity::getInnerCode,innerCode);
        }
        this.page(page,queryWrapper);

        return Pager.build(page);
    }


    @Override
    public Integer getCountByOwnerId(Integer ownerId) {
        LambdaQueryWrapper<VendingMachineEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(VendingMachineEntity::getOwnerId,ownerId);

        return (int) this.count(qw);
    }

    @Override
    public int inventory(int percent, VendingMachineEntity vmEntity) {

        //计算警戒线的值
        int maxCapacity = vmEntity.getType().getChannelMaxCapacity(); //售货机货道最大容量
        int alertValue =  (int)(maxCapacity * (float)percent/100);  //警戒值
        log.info("alertValue"+alertValue);
        //统计缺货货道数量
        QueryWrapper<ChannelEntity> channelQueryWrapper=new QueryWrapper<>();
        channelQueryWrapper.lambda()
                .eq(ChannelEntity::getVmId,vmEntity.getId()  )//售货机Id
                .ne(ChannelEntity::getSkuId, 0L )
                .le(ChannelEntity::getCurrentCapacity,alertValue);

        return (int) channelService.count(channelQueryWrapper);

    }

    @Override
    public void sendSupplyTask(VendingMachineEntity vmEntity) {

        //查询售货机的货道列表（ skuId!=0 ）
        QueryWrapper<ChannelEntity> channelQueryWrapper=new QueryWrapper<>();
        channelQueryWrapper.lambda()
                .eq(ChannelEntity::getVmId,vmEntity.getId()  )//售货机Id
                .ne(ChannelEntity::getSkuId, 0L );

        //货道列表
        List<ChannelEntity> channelList = channelService.list(channelQueryWrapper);
        //补货列表
        List<SupplyChannel> supplyChannelList = channelList.stream().map(c -> {
            SupplyChannel supplyChannel = new SupplyChannel();
            supplyChannel.setChannelId(c.getChannelCode());//货道编号
            supplyChannel.setCapacity(c.getMaxCapacity() - c.getCurrentCapacity());//补货量
            supplyChannel.setSkuId(c.getSkuId());
            supplyChannel.setSkuName(c.getSku().getSkuName());
            supplyChannel.setSkuImage(c.getSku().getSkuImage());
            return supplyChannel;
        }).collect(Collectors.toList());

        //构建补货协议数据
        SupplyCfg supplyCfg=new SupplyCfg();
        supplyCfg.setInnerCode(vmEntity.getInnerCode());
        supplyCfg.setSupplyData(supplyChannelList);
        supplyCfg.setMsgType("supplyTask");

        try {
            mqttProducer.send(TopicConfig.SUPPLY_TOPIC,2,supplyCfg);
            XxlJobHelper.log("发送补货数据："+ JsonUtil.serialize(supplyCfg));
        } catch (JsonProcessingException e) {
            log.error("sendSupplyTask", e);
        }


    }

    @Override
    public Boolean hasCapacity(String innerCode,Long skuId) {
        var qw = new LambdaQueryWrapper<ChannelEntity>();
        qw
                .eq(ChannelEntity::getInnerCode,innerCode)
                .eq(ChannelEntity::getSkuId,skuId)
                .gt(ChannelEntity::getCurrentCapacity,0);

        return (int) channelService.count(qw) > 0;
    }

    @Override
    public Boolean setVMDistance(VMDistance vmDistance) {

        var vmEntity = this.findByInnerCode(vmDistance.getInnerCode());//查询售货机
        if(vmEntity==null){
            throw new LogicException("该设备编号不存在"+vmDistance.getInnerCode());
        }

        //向es中存入
        Map<String,Object> document = new HashMap<>();
        document.put("addr", vmEntity.getNode().getAddr());
        document.put("innerCode", vmDistance.getInnerCode());
        document.put("nodeName", vmEntity.getNode().getName());
        document.put("typeName", vmEntity.getType().getName());
        document.put("location", vmDistance.getLat()+","+vmDistance.getLon());

        try {
            eslClient.index( i -> i.index("vm").id(vmDistance.getInnerCode()).document(document) );
        } catch (Exception e) {
            log.error("if", e);
            log.error("保存售货机位置信息失败",e);
            return false;
        }

        //向数据库中保存

        vmEntity.setLatitude(vmDistance.getLat());
        vmEntity.setLongitudes(vmDistance.getLon());
        this.updateById(vmEntity);

        return true;
    }

    @Override
    public List<VmInfoDTO> search(VmSearch vmSearch) {

        //1.封装查询条件：以经纬度为圆心、distance 为半径（沿用原单位 km）
        GeoLocation center = GeoLocation.of(g -> g.latlon(l ->
                l.lat(vmSearch.getLat()).lon(vmSearch.getLon())));

        var distanceQuery = co.elastic.clients.elasticsearch._types.query_dsl.Query.of(q -> q
                .geoDistance(g -> g.field("location")
                        .distance(vmSearch.getDistance() + "km")//设置半径
                        .location(center)//设置圆心
                        .distanceType(GeoDistanceType.Arc)));

        //排序（由近到远，ARC 精准度优先）
        var distanceSort = co.elastic.clients.elasticsearch._types.SortOptions.of(o -> o
                .geoDistance(g -> g.field("location")
                        .location(center)
                        .order(SortOrder.Asc)
                        .unit(DistanceUnit.Kilometers)
                        .mode(SortMode.Min)
                        .distanceType(GeoDistanceType.Arc)));

        try {
            var resp = eslClient.search(s -> s
                            .index("vm")
                            .query(q -> q.bool(b -> b.must(distanceQuery)))
                            .sort(distanceSort),
                    Map.class);

            if(resp.hits().total() == null || resp.hits().total().value() <= 0){
                return Lists.newArrayList();
            }

            //2.封装查询结果
            List<VmInfoDTO> vmInfoList= Lists.newArrayList();
            for(var h : resp.hits().hits()){
                VmInfoDTO vmInfo = JsonUtil.getByJson(JsonUtil.serialize(h.source()), VmInfoDTO.class);
                if(h.sort()!=null && !h.sort().isEmpty()){
                    //查询结果距离圆心的长度
                    vmInfo.setDistance( (int)(double)h.sort().get(0).doubleValue() );
                }
                vmInfoList.add(vmInfo);
            }

            return vmInfoList;
        } catch (Exception e) {
            log.error("if", e);
            return Lists.newArrayList();
        }
    }


    /**
     * 生成售货机InnerCode
     * @param nodeId 点位Id
     * @return
     */
    private String generateInnerCode(long nodeId){
        NodeEntity nodeEntity = nodeService.getById(nodeId);

        StringBuilder sbInnerCode = new StringBuilder(nodeEntity.getArea().getCityCode());

        int count = getCountByArea(nodeEntity.getArea());
        sbInnerCode.append(Strings.padStart(String.valueOf(count+1),5,'0'));

        return sbInnerCode.toString();
    }

    /**
     * 创建货道
     * @param vm
     * @return
     */
    private boolean createChannel(VendingMachineEntity vm){
        VmTypeEntity vmType = vmTypeService.getById(vm.getVmType());

        for(int i = 1; i <= vmType.getVmRow(); i++) {
            for(int j = 1; j <= vmType.getVmCol(); j++) {
                ChannelEntity channel = new ChannelEntity();
                channel.setChannelCode(i+"-"+j);
                channel.setCurrentCapacity(0);
                channel.setInnerCode(vm.getInnerCode());
                channel.setLastSupplyTime(vm.getLastSupplyTime());
                channel.setMaxCapacity(vmType.getChannelMaxCapacity());
                channel.setVmId(vm.getId());
                channelService.save(channel);
            }
        }

        return true;
    }

    /**
     * 获取某一地区下售货机数量
     * @param area
     * @return
     */
    private int getCountByArea(AreaEntity area){
        QueryWrapper<VendingMachineEntity> qw = new QueryWrapper<>();
        qw.lambda()
                .eq(VendingMachineEntity::getCityCode,area.getCityCode())
                .isNotNull(VendingMachineEntity::getInnerCode)
                .ne(VendingMachineEntity::getInnerCode,"");

        return (int) this.count(qw);
    }

    /**
     * 发送缺货告警信息
     * @param innerCode
     * @param isFault true--缺货状态;false--不缺货状态
     */
    private void notifyGoodsStatus(String innerCode,boolean isFault){
        VmStatusContract contract = new VmStatusContract();
        contract.setNeedResp(false);
        contract.setSn(0);
        contract.setInnerCode(innerCode);

        StatusInfo statusInfo = new StatusInfo();
        statusInfo.setStatus(isFault);
        statusInfo.setStatusCode("10003");
        List<StatusInfo> statusInfos = Lists.newArrayList();
        statusInfos.add(statusInfo);
        contract.setStatusInfo(statusInfos);

        try {
            //  发送设备不缺货消息(置设备为不缺货)
            mqttProducer.send(TopicConfig.VM_STATUS_TOPIC,2,contract);
        } catch (JsonProcessingException e) {
            log.error("serialize error.",e);
        }
    }

    /**
     * 生成售货机的clientId
     * @param innerCode
     * @return
     */
    private String generateClientId(String innerCode){
        String clientId = System.currentTimeMillis()+innerCode;

        return org.springframework.util.DigestUtils.md5DigestAsHex(clientId.getBytes());
    }
}
