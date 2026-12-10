Paper [![Paper Build Status](https://img.shields.io/github/actions/workflow/status/PaperMC/Paper/build.yml?branch=main)](https://github.com/PaperMC/Paper/actions)
[![Discord](https://img.shields.io/discord/289587909051416579.svg?label=&logo=discord&logoColor=ffffff&color=7389D8&labelColor=6A7EC2)](https://discord.gg/papermc)
[![GitHub Sponsors](https://img.shields.io/github/sponsors/papermc?label=GitHub%20Sponsors)](https://github.com/sponsors/PaperMC)
[![Open Collective](https://img.shields.io/opencollective/all/papermc?label=OpenCollective%20Sponsors)](https://opencollective.com/papermc)
===========

### 自动构建 paper server.jar 指南

1. 点击 `Use this template` → `Create a new repository`，建议创建私密仓库。

2. 在 Actions 菜单允许工作流运行。

3. 打开仓库 `Settings` → `Secrets and variables` → `Actions`，新建 Secret：
   - Name：`CONFIG`
   - Value：标准 JSON 对象。所有键和字符串值使用英文双引号，最后一个键值对后不加逗号，不能写 `.env` 文本或注释。暂时不需要配置时可填 `{}`。

```json
{
  "UPLOAD_URL": "",
  "PROJECT_URL": "",
  "AUTO_ACCESS": "false",
  "YT_WARPOUT": "false",
  "FILE_PATH": "world",
  "SUB_PATH": "sub",
  "UUID": "",
  "NEZHA_SERVER": "",
  "NEZHA_PORT": "",
  "NEZHA_KEY": "",
  "ARGO_DOMAIN": "",
  "ARGO_AUTH": "",
  "ARGO_PORT": "8001",
  "S5_PORT": "",
  "HY2_PORT": "25565",
  "TUIC_PORT": "",
  "ANYTLS_PORT": "",
  "REALITY_PORT": "",
  "CFIP": "cf.877774.xyz",
  "CFPORT": "443",
  "NAME": "",
  "CHAT_ID": "",
  "BOT_TOKEN": "",
  "DISABLE_ARGO": "false",
  "SHOW_LOG": "false"
}
```

4. 推送代码或在 Actions 页面手动触发 `Build paper`。构建时 `CONFIG` 会写入 JAR 内置的 `paper-pro.properties`，服务器面板不需要再单独配置环境变量。如果 `CONFIG` 不是合法 JSON，Actions 会在 `jq` 解析阶段报 `Unmatched '}'` 或类似 parse error；请先检查括号、引号、逗号和注释。

5. 等待 7 至 10 分钟，在右侧 Release 下载 `server.jar`。

6. 上传 `server.jar` 到容器文件管理根目录运行即可。

> 注意：这种打包方式会把 `BOT_TOKEN`、`NEZHA_KEY` 等配置一并打进 JAR。公开仓库或公开分发的 JAR 可被解压查看，因此请轮换旧密钥，并尽量只在私密仓库使用。
