# 杨树种质资源信息管理系统 — LLM / 协作者交接文档

> 目的：让其他大模型或新开发者 **10 分钟内** 知道技术栈、目录、扩展点与常见坑。

---

## 1. 项目一句话

**前后端分离**的种质资源后台：Java **Spring Boot 3** + **MyBatis** + **MySQL 8** + **Redis**；前端 **Vue 3 + Vite + Element Plus**；安全 **JWT + RBAC**；论文亮点为 **标签加权相似度推荐** 与 **TF-IDF+共现查询联想**。

---

## 2. 仓库根目录

| 路径 | 说明 |
|------|------|
| `backend/` | Maven 工程，主包名 `com.poplar.germplasm` |
| `frontend/` | Vite + Vue3，开发端口 5173，代理 `/api` → 8080 |
| `docker-compose.yml` | 可选：MySQL 8 + Redis 7 |
| `运行后端.bat` / `运行前端.bat` | Windows 一键脚本 |
| `docs/` | 运行说明、PPT 大纲、本文档 |
| `README.md` | 系统说明与答辩导读（主文档） |

---

## 3. 后端分层（必读）

```
com.poplar.germplasm
├── PoplarGermplasmApplication.java   # 入口 + @MapperScan + @EnableCaching
├── config/          # Security、CORS、Redis、JWT 配置、OpenAPI、DataInitializer
├── controller/      # REST，统一返回 ApiResponse&lt;T&gt;
├── service/         # 业务逻辑；推荐/联想核心算法在此包
├── mapper/          # MyBatis 接口
├── entity/          # 与表字段对应的 POJO
├── dto/             # 传输对象（登录、导入行、推荐项等）
├── security/        # JwtUtils、JwtAuthFilter
└── common/          # ApiResponse、GlobalExceptionHandler
```

**资源文件**

- `src/main/resources/application.yml`：公共配置（**勿提交真实密码**）  
- `src/main/resources/application-local.yml`：**本机密码**，已在 `.gitignore`  
- `src/main/resources/mapper/*.xml`：SQL 与动态条件  
- `src/main/resources/db/schema-tables.sql`：Spring `sql.init` 自动建表  

---

## 4. 前端结构

```
frontend/src
├── api/           # 按模块封装的 axios 调用
├── router/        # 路由 + 登录守卫
├── stores/user.js # Pinia：token、用户名、角色
├── utils/request.js  # 拦截器：Bearer、401 跳转登录
├── views/         # 页面：Login、Layout、Germplasm*、TagManager、SearchPage…
└── styles/theme.css  # 林业绿主题覆盖 Element Plus
```

---

## 5. 关键业务与类名速查

| 功能 | 主要类/文件 |
|------|-------------|
| 登录 JWT | `AuthController`、`AuthService`、`JwtUtils`、`JwtAuthFilter` |
| 种质 CRUD / 导入导出 | `GermplasmController`、`GermplasmService`、`GermplasmMapper.xml` |
| 多时期性状 | `TraitController`、`TraitService`、`trait_record` 表 |
| 谱系 CTE | `PedigreeController`、`PedigreeService`、`GermplasmMapper.xml` 中 `selectAncestors`/`selectDescendants` |
| 相似度推荐 | `TagSimilarityCalculator`、`RecommendService`、`/api/recommend/{id}` |
| 查询联想 | `QuerySuggestionService`、`SearchController`、`synonym` + `query_log` |
| 标签绑定 | `TagService`、`TagController`、`germplasm_tag` |
| 规则权重 | `rule_config` 表、`RuleConfigService`、`RuleConfigController`（ADMIN） |
| 健康检查 | `HealthController` → `GET /api/health` |
| API 文档 | SpringDoc → `/swagger-ui/index.html` |

---

## 6. 安全与放行路径

在 `SecurityConfig` 中 **permitAll**：`/api/auth/login`、`/register`、`/api/germplasm/template`（GET）、`/api/health`、`/swagger-ui/**`、`/v3/api-docs/**`。  
其余 `/api/**` 需 **Authorization: Bearer &lt;token&gt;**。

---

## 7. 扩展时建议遵守的约定

1. **新表**：先改 `schema-tables.sql`（或迁移工具），再 `entity` → `mapper` 接口 + XML → `service` → `controller`。  
2. **新接口**：返回 `ApiResponse`，异常抛 `IllegalArgumentException` 或交给 `GlobalExceptionHandler`。  
3. **需管理员**：Controller 方法加 `@PreAuthorize("hasRole('ADMIN')")`。  
4. **推荐缓存**：改标签或种质关联后调用 `RecommendService.evictCache(germplasmId)`。  
5. **前端**：新页面在 `router` 加 `meta.title` 以便 Layout 面包屑显示。

---

## 8. 常见故障

- **Unknown database**：JDBC URL 已含 `createDatabaseIfNotExist=true`，仍失败则查账号权限。  
- **Redis 连接失败**：后端默认强依赖 Redis；先起 Redis 或需改代码做降级（当前未实现）。  
- **MyBatis XML 未加载**：检查 `application.yml` 的 `mapper-locations` 与接口 `@Mapper`。  
- **JWT 过期**：默认 7 天，改 `jwt.expiration-ms`。

---

## 9. 答辩相关代码锚点

- 公式实现：`TagSimilarityCalculator.java`、`QuerySuggestionService.java`  
- 可解释推荐文案：`TagSimilarityCalculator.explain`  
- 谱系 SQL：`GermplasmMapper.xml` 内 `WITH RECURSIVE`  

将此文档与根目录 `README.md` 一并提供给协助开发的 LLM 即可快速上手。
