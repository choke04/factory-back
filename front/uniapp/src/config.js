// 应用全局配置
const config = {
  baseUrl: 'http://admin.kj-hb.com:81/prod-api',
   //cloud后台网关地址
  // baseUrl: 'http://localhost:81/dev-api',
  clientID: '428a8310cd442757ae699df5d894f051',
   // 应用信息
  appInfo: {
     // 应用名称
    name: "江苏凯骏环保设备有限公司生产管理系统",
     // 应用版本
    version: "0.0.1",
     // 应用logo
    logo: "/static/logo.png",
     // 官方网站
    //  site_url: "http://ruoyi.vip",
     // 政策协议
    agreements: [{
          title: "隐私政策",
        //  url: "https://ruoyi.vip/protocol.html"
      },
      {
        title: "用户服务协议",
        //  url: "https://ruoyi.vip/protocol.html"
      }
    ]
  }
}

export default config
