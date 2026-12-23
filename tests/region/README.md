# 按地区统计本人订单
JDK 17+、Python 3.10+、Maven。在 tests/region 目录运行 PowerShell。pom 只负责解析依赖。
    mvn dependency:build-classpath "-Dmdep.outputFile=deps.txt"
    python ../../scripts/verify.py (Get-Content deps.txt -Raw).Trim()

测试直接调用控制器和服务，用替身仓储验证映射。读取仓储注解，由 Hibernate MySQL 方言生成 SQL，截取后在 SQLite 内存库手动绑定参数。仅适用于示例版本和 SQL 形状。未启动 HTTP、Spring Data 代理或真实 MySQL。Principal 名称假定为可信的唯一用户键，金额单位分，时间为整数时间戳，地区不可空。此为测试夹具，不是部署应用。

