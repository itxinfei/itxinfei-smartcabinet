package com.itxinfei.cabinet.business.msgHandler;

import com.google.common.base.Strings;
import com.itxinfei.cabinet.annotations.ProcessType;
import com.itxinfei.cabinet.business.MsgHandler;
import com.itxinfei.cabinet.common.VMSystem;
import com.itxinfei.cabinet.contract.TaskCompleteContract;
import com.itxinfei.cabinet.service.VendingMachineService;
import com.itxinfei.cabinet.utils.JsonUtil;
import com.itxinfei.cabinet.viewmodel.VMDistance;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 工单完成处理
 */
@Component
@ProcessType("taskCompleted")
public class TaskCompletedMsgHandler implements MsgHandler {

    @Autowired
    private VendingMachineService vmService;//售货机服务


    @Override
    public void process(String jsonMsg) throws IOException {
        TaskCompleteContract taskCompleteContract= JsonUtil.getByJson(jsonMsg, TaskCompleteContract.class );
        if(taskCompleteContract==null || Strings.isNullOrEmpty(taskCompleteContract.getInnerCode())  ) return;

        //如果是投放工单，将售货机修改为运营状态
        if( taskCompleteContract.getTaskType()== VMSystem.TASK_TYPE_DEPLOY){
            vmService.updateStatus(  taskCompleteContract.getInnerCode(), VMSystem.VM_STATUS_RUNNING   );
            //todo :保存设备的坐标（数据库+es）
            var vmDistance=new VMDistance();
            BeanUtils.copyProperties( taskCompleteContract,vmDistance );
            vmService.setVMDistance(vmDistance );
        }

        //如果是撤机工单，将售货机修改为撤机状态
        if( taskCompleteContract.getTaskType()== VMSystem.TASK_TYPE_REVOKE){
            vmService.updateStatus(  taskCompleteContract.getInnerCode(), VMSystem.VM_STATUS_REVOKE  );
        }
    }



}
