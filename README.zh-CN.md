# Java JPA 开发规范

[English](README.md) · [MIT 许可](LICENSE)

适用于 Spring Data JPA 开发、修复和只读审查。主规则用英文，详细规范与业务注释用中文。安装无需添加项目依赖。

## 使用

将仓库根目录复制为用户目录下的 `.agents/skills/enterprise-java-jpa-standard`，或放在项目的同名相对路径。先备份旧版，避免多份同名 Skill。新会话中输入：

> $enterprise-java-jpa-standard 按地区汇总本人订单，支持标签筛选和分页。相同金额的两笔订单都要计入，一笔订单命中多个标签只算一次。

[四层示例](examples/metrics/sample/controller/MetricController.java) 使用可信身份限定查询范围。[聚合规范](references/aggregation.md) 解释零值、无数据和分组总数的区别。

## 在仓库根目录验证

需要 JDK 17、Python 3.10+ 和 Maven。PowerShell 示例：

```powershell
python scripts/check.py
python tests/architecture.py
mvn -B -f tests/region/pom.xml dependency:build-classpath "-Dmdep.outputFile=deps.txt"
python scripts/verify.py (Get-Content tests/region/deps.txt -Raw).Trim() --h2
```

用 `java scripts/ArchitectureCheck.java 源码目录` 检查控制器仓储字段、字段注入和显式循环内的仓储调用。按类型名和变量名识别，可能漏掉别名、流操作和间接调用。仅将结果作为审查线索。

地区报表用 SQLite 验证生成的 SQL，指标统计用 H2 验证仓储代理。生产方言和模型增益需分别验证，见[行为评估](tests/scenarios.md)。
