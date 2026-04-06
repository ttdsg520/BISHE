# 杨树种质资源信息管理系统

本科毕业设计项目：**B/S 架构**、**前后端分离**，实现杨树种质资源的录入检索、多时期性状与生长曲线、无性系谱系追溯，以及论文中的 **标签加权相似度推荐** 与 **查询语义联想**。

---

## 一、下次怎么运行？（最短路径）

1. 启动 **MySQL 8**、**Redis**。  
2. 确认 `backend/src/main/resources/application-local.yml` 里数据库账号密码正确（没有则从 `application-local.example.yml` 复制改名）。  
3. 双击 **`运行后端.bat`**，等待出现 `Started PoplarGermplasmApplication`。  
4. 双击 **`运行前端.bat`**，浏览器打开 **http://localhost:5173**。  
5. 登录：**admin** / **admin123**。

更细的排错与说明见：**[docs/小白运行步骤.md](docs/小白运行步骤.md)**。

---

## 二、系统架构（答辩时可用口头+画图）

```mermaid
flowchart TB
  subgraph client [表现层]
    Vue[Vue3 + Element Plus + ECharts]
  end
  subgraph server [业务与接口层]
    C[Controller REST]
    S[Service 业务与算法]
    Sec[Spring Security + JWT]
    Vue -->|JSON /api| C
    C --> Sec
    C --> S
  end
  subgraph data [数据层]
    M[MyBatis Mapper XML]
    DB[(MySQL 8)]
    R[(Redis 缓存推荐)]
    S --> M
    M --> DB
    S --> R
  end
```

**数据流简述**：浏览器通过 Axios 带 JWT 访问后端；Controller 做参数校验与路由；Service 封装种质/性状/标签/推荐等业务；MyBatis 执行 SQL；推荐结果可写入 Redis 加速。

---

## 三、仓库目录与代码职责

| 位置 | 作用 |
|------|------|
| `backend/src/main/java/.../controller` | 对外 REST 接口，返回统一 `ApiResponse` |
| `backend/.../service` | 业务逻辑；**TagSimilarityCalculator**、**RecommendService**、**QuerySuggestionService** 为论文核心 |
| `backend/.../mapper` + `resources/mapper/*.xml` | MyBatis 数据访问；谱系 **递归 CTE** 在 `GermplasmMapper.xml` |
| `backend/.../entity` | 与表结构对应的实体类 |
| `backend/.../config` | 安全、跨域、Redis、JWT、OpenAPI、启动时 **DataInitializer** 种子数据 |
| `backend/.../security` | JWT 生成、解析、过滤器 |
| `backend/src/main/resources/db/` | `schema.sql` 手工全量脚本；`schema-tables.sql` 由 Spring 自动执行建表 |
| `frontend/src/views` | 各页面：登录、布局、种质列表/详情、标签、检索、规则配置 |
| `frontend/src/api` | 与后端路径对应的请求封装 |
| `frontend/src/styles/theme.css` | **林业绿**主题与 Element Plus 视觉覆盖 |

---

## 四、核心功能与对应实现（读懂项目地图）

1. **用户与权限**：`SysUser`、`AuthController`、`JwtAuthFilter`；角色 `ADMIN` / `USER`，`@PreAuthorize` 控制标签删除、规则配置等。  
2. **种质资源**：`Germplasm` 表含父本/母本 ID；`GermplasmController` 分页、CRUD、EasyExcel 导入导出。  
3. **多时期性状**：`trait_record`；`TraitController` + 曲线数据供 ECharts。  
4. **谱系**：`PedigreeService` + `GermplasmMapper` 中 `WITH RECURSIVE` 查祖先/后代；前端 ECharts **树图**展示子代。  
5. **标签与推荐**：`tag` / `germplasm_tag`；**相似度公式**在 `TagSimilarityCalculator`；**Top-N** 与 Redis 缓存在 `RecommendService`。  
6. **语义联想**：`QuerySuggestionService`（TF-IDF 简化 + 查询日志）；`synonym` 表扩展词；`SearchController`。  
7. **规则可调**：`rule_config` 表 + `RuleConfigController`（管理员）。  

---

## 五、与本机环境相关的地址

| 说明 | URL |
|------|-----|
| 后端 API | http://localhost:8080 |
| 健康检查（数据库是否连通） | http://localhost:8080/api/health |
| Swagger / OpenAPI 文档 | http://localhost:8080/swagger-ui/index.html |
| 前端 | http://localhost:5173（以 Vite 终端输出为准） |

---

## 六、配置说明（MySQL / Redis）

- **公共配置**：`backend/src/main/resources/application.yml`  
- **本机密码等敏感项**：`application-local.yml`（**已加入 .gitignore**，勿推送到公开仓库）  
- 也可用环境变量 **`MYSQL_PASSWORD`** 覆盖数据源密码。  
- **可选 Docker**：根目录 `docker compose up -d` 启动 MySQL+Redis（注意与本机 3306 端口冲突）。

---

## 七、答辩与文档索引

| 文档 | 用途 |
|------|------|
| [docs/小白运行步骤.md](docs/小白运行步骤.md) | 逐步运行与常见问题 |
| [docs/答辩PPT大纲.md](docs/答辩PPT大纲.md) | PPT 章节划分与演讲节奏 |
| [docs/LLM_HANDOVER.md](docs/LLM_HANDOVER.md) | 给其他大模型/协作者的交接说明 |

---

## 八、五项建设性改进（已落地）

| # | 问题 | 改进内容 |
|---|------|----------|
| 1 | 数据库密码写在公共配置不安全、不便协作 | 使用 **`application-local.yml`** 合并敏感配置，**`.gitignore` 忽略**；提供 **`application-local.example.yml`** 模板。 |
| 2 | 接口多、答辩现场不便演示与测试 | 集成 **SpringDoc OpenAPI**，浏览器打开 **Swagger UI** 即可查看与调试（登录后填 Bearer）。 |
| 3 | 无法快速判断服务与数据库是否正常 | 新增 **`GET /api/health`**，检测数据源连通性并返回 JSON。 |
| 4 | 新手环境差异大、依赖难装 | 提供根目录 **`docker-compose.yml`**（可选）及 Windows **`运行后端.bat` / `运行前端.bat`**。 |
| 5 | 界面偏默认、缺少专业感 | 前端增加 **`theme.css` 林业绿主题**；重做 **登录/注册/布局/首页** 的版式与信息层级。 |

---

## 九、安全提示

- 你曾在对话中提供过 MySQL 密码，**若仓库将公开，请立即修改数据库密码**并更新 `application-local.yml`。  
- `jwt.secret` 生产环境应使用更长随机串并保密。  

---

## 十、技术栈版本（便于写论文「环境」章节）

- JDK **17**、Spring Boot **3.2.x**、MyBatis **3.0.x**、MySQL **8.0**、Redis **6+**  
- Vue **3**、Vite **5**、Element Plus **2**、ECharts **5**  

祝答辩顺利。
