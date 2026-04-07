// @/utils/payUtil.js
import { ElMessage } from 'element-plus'

export const alipayCommonPay = async ({ orderNo, setPayLoading, refreshOrderList }) => {
    try {
        setPayLoading(true)

        // 1. 同步打开新窗口（用户点击事件内执行，不被拦截）
        const windowWidth = 600
        const windowHeight = 800
        const left = (window.screen.width - windowWidth) / 2
        const top = (window.screen.height - windowHeight) / 2
        const newWindow = window.open(
            '', '_blank',
            `width=${windowWidth},height=${windowHeight},left=${left},top=${top},scrollbars=yes`
        )

        if (!newWindow) {
            ElMessage.error('请允许弹窗后重试')
            setPayLoading(false)
            return false
        }

        // 2. 新窗口显示加载提示
        newWindow.document.write(`
      <html lang="zh-CN">
      <head><meta charset="UTF-8"><title>支付加载中</title>
      <style>
        body { margin:0; padding:40px; text-align:center; font-family:sans-serif; }
        .loading { font-size:16px; color:#303133; margin-top:20px; }
      </style>
      </head>
      <body>
        <div class="loading">正在加载支付宝支付页面...</div>
      </body>
      </html>
    `)

        // 3. 跳转支付页（后端接口地址需与实际一致）
        const payUrl = `http://localhost:10010/alipay/pay?orderNo=${orderNo}`
        newWindow.location.href = payUrl

        // 4. 监控窗口关闭，刷新订单
        const timer = setInterval(() => {
            if (newWindow.closed) {
                clearInterval(timer)
                setPayLoading(false)
                ElMessage.success('支付流程结束，刷新订单中...')
                refreshOrderList()
            }
        }, 1000)

        return true
    } catch (error) {
        ElMessage.error(`支付失败：${error.message}`)
        setPayLoading(false)
        return false
    }
}