import useDictStore from '@/store/modules/dict'

/**
 * 本地字典表
 *
 * 后端 itxinfei-smartcabinet 没有 /system/dict/data 接口，字典取值以
 * com.itxinfei.cabinet.common.VMSystem 中的常量为准内置在这里，避免请求 404。
 * business_type / emp_status / task_create_type 后端既无常量也无接口，
 * 先给空数组，页面下拉为空但不报错，待后端补齐。
 */
const LOCAL_DICT = {
  vm_status: [
    { label: '未投放', value: '0', elTagType: 'info' },
    { label: '运营中', value: '1', elTagType: 'success' },
    { label: '已撤机', value: '3', elTagType: 'danger' }
  ],
  task_status: [
    { label: '待处理', value: '1', elTagType: 'warning' },
    { label: '进行中', value: '2', elTagType: 'primary' },
    { label: '已取消', value: '3', elTagType: 'info' },
    { label: '已完成', value: '4', elTagType: 'success' }
  ],
  order_status: [
    { label: '已创建', value: '0', elTagType: 'info' },
    { label: '已支付', value: '1', elTagType: 'warning' },
    { label: '出货成功', value: '2', elTagType: 'success' },
    { label: '出货失败', value: '3', elTagType: 'danger' },
    { label: '已失效', value: '4', elTagType: 'info' }
  ],
  business_type: [],
  emp_status: [],
  task_create_type: []
}

/**
 * 获取字典数据
 */
export function useDict(...args) {
  const res = ref({})
  args.forEach((dictType) => {
    const cached = useDictStore().getDict(dictType)
    res.value[dictType] = cached || LOCAL_DICT[dictType] || []
  })
  return toRefs(res.value)
}
