# 示例二 · 分页读取与原子更新

以下为独立片段，省略 imports 与项目已有类型。假设 Java 17，InventoryItem 使用 Long 主键、String 租户、整数库存和 Long 版本；租户内所有记录可读，写操作另需角色授权。存在更细对象权限时将其加入数据、总数与更新条件。

## Repository 内的方法

```java
@Query(value = """
    select i.id as id, i.available as available from InventoryItem i
    where i.tenantId = :tenant and i.active = true
    order by i.available desc, i.id asc
    """, countQuery = """
    select count(i.id) from InventoryItem i
    where i.tenantId = :tenant and i.active = true
    """)
Page<ItemView> listActive(@Param("tenant") String tenant, Pageable pageable);

@Modifying
@Query("""
    update InventoryItem i
       set i.available = i.available - :quantity, i.version = i.version + 1
     where i.id = :id and i.tenantId = :tenant and i.active = true
       and i.available >= :quantity and i.version = :expected
    """)
int reserve(@Param("tenant") String tenant, @Param("id") Long id,
            @Param("quantity") int quantity, @Param("expected") long expected);
```

ItemView 定义 Long getId() 和 Integer getAvailable()。分页入口校验范围并传未另加排序的 Pageable。Service 将 Page<ItemView> 映射成项目响应，避免向 Controller 暴露投影。

## 四层写入路径

Controller 校验请求格式，调用 InventoryService.reserve。ServiceImpl 中的公开方法如下。access 和异常类型由项目提供，拒绝访问和冲突按统一错误契约映射。

```java
@Override
@Transactional
public void reserve(Long id, int quantity, long expected) {
    if (id == null || quantity <= 0) {
        throw new IllegalArgumentException("Invalid inventory request");
    }
    String tenant = access.requireInventoryWriteTenant();
    if (repository.reserve(tenant, id, quantity, expected) != 1) {
        throw new ReservationConflictException();
    }
}
```

假设冲突为运行时异常，当前事务没有已托管的目标实体，也不依赖实体更新回调。若调用方可能持有该实体，需处理刷新和审计。此例保护库存与版本；跨请求幂等还需独立业务键以及与扣减一起提交的结果记录。

## 回归场景

- 两条库存相同的记录，每页一条，按 ID 升序跨页无重复，总数不包含其他租户。
- 初始库存 5、版本 7，两个独立事务都按版本 7 扣 4，只有一个成功，最终库存 1、版本 8。
- 扣减后在同一事务抛出运行时异常，事务结束后重新查询应仍为 5、版本 7。
- 数量为零或负数不发更新。其他租户、禁用记录、旧版本或库存不足均不改变数据。
