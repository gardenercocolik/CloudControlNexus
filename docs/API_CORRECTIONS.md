# API 文档修正说明

## 📋 发现的问题和修正

### 1. 用户模块API修正

#### ❌ 原错误：重置密码API方法错误
**文档中写的**:
```
PUT /api/users/{id}/reset-password
```

**实际后端**:
```
POST /api/users/{id}/reset-password
```

**修正**: 已更新文档和前端API为POST方法

---

#### ❌ 原错误：切换状态API方法错误
**文档中写的**:
```
PUT /api/users/{id}/toggle-status
```

**实际后端**:
```
POST /api/users/{id}/toggle-status
```

**修正**: 已更新文档和前端API为POST方法

---

### 2. 指令模块API修正

#### ❌ 原错误：执行指令API端点错误
**前端原代码**:
```typescript
executeCommands(data: { commandIds: number[] })
POST /api/commands/execute
Body: { commandIds: [1, 2, 3] }
```

**实际后端**:
```java
@PostMapping("/{id}/execute")
POST /api/commands/{id}/execute
```

**修正**: 
- 前端API改为 `executeCommand(id: number)`
- 使用单个ID调用，不是批量

---

#### ❌ 原错误：取消指令API端点错误
**前端原代码**:
```typescript
cancelCommands(data: { commandIds: number[] })
POST /api/commands/cancel
```

**实际后端**:
```java
@PostMapping("/{id}/cancel")
POST /api/commands/{id}/cancel
```

**修正**: 
- 前端API改为 `cancelCommand(id: number)`
- 使用单个ID调用

---

#### ❌ 原错误：创建指令请求字段错误
**前端原代码**:
```typescript
{
  terminalId: number;
  cmdNum: number;
  method?: string;
  requestBody?: string;
}
```

**实际后端**:
```java
public class CommandRequest {
    private Integer terminalId;  // 终端ID
    private Integer cmdNum;      // 指令类型编号
    private Object value;        // 指令参数值
}
```

**修正**: 
- 删除 `method` 字段
- 将 `requestBody` 改为 `value`
- `value` 可以是任意类型（根据指令类型）

---

### 3. 前端登录字段修正

#### ❌ 原错误：登录请求字段名不匹配
**前端原代码**:
```javascript
{
  usernameOrEmail: "admin",
  password: "123456"
}
```

**实际后端需要**:
```java
public class UserLoginRequest {
    private String log;  // 用户名或邮箱
    private String pwd;  // 密码
}
```

**修正**: 
```javascript
{
  log: "admin",    // 后端字段名
  pwd: "123456"    // 后端字段名
}
```

---

## ✅ 已修正的文件

### 前端API文件
1. ✅ `frontend/src/api/auth.ts`
   - 修正 resetPassword 为 POST
   - 修正 toggleUserStatus 为 POST

2. ✅ `frontend/src/api/command.ts`
   - 修正 executeCommand 端点为 `/commands/{id}/execute`
   - 修正 cancelCommand 端点为 `/commands/{id}/cancel`
   - 修正 CommandCreateRequest 字段（method → 删除，requestBody → value）

3. ✅ `frontend/src/stores/auth.ts`
   - 修正登录字段：usernameOrEmail → log, password → pwd

### 前端页面文件
4. ✅ `frontend/src/pages/command/CommandSend.vue`
   - 使用正确的字段：terminalId, cmdNum, value

5. ✅ `frontend/src/pages/command/CommandHistory.vue`
   - 使用 executeCommand(id) 替代 executeCommands

6. ✅ `frontend/src/pages/command/CommandDetail.vue`
   - 使用 executeCommand(id) 替代 executeCommands

---

## 📊 完整API对照表

### 用户模块

| API端点 | 方法 | 权限 | 说明 |
|---------|------|------|------|
| `/users/auth/register` | POST | 公开 | 用户注册 |
| `/users/auth/login` | POST | 公开 | 用户登录 |
| `/users/auth/refresh` | POST | 公开 | 刷新Token |
| `/users/me` | GET | 需认证 | 获取当前用户 |
| `/users` | GET | MANAGER | 获取所有用户 |
| `/users/page` | GET | MANAGER | 分页查询用户 |
| `/users/{id}` | GET | MANAGER/本人 | 获取指定用户 |
| `/users` | POST | MANAGER | 创建用户 |
| `/users/{id}` | PUT | MANAGER/本人 | 更新用户 |
| `/users/{id}` | DELETE | MANAGER | 删除用户 |
| `/users/{id}/reset-password` | **POST** | MANAGER/本人 | 重置密码 ✅ |
| `/users/{id}/toggle-status` | **POST** | MANAGER | 切换状态 ✅ |

### 终端模块

| API端点 | 方法 | 权限 | 说明 |
|---------|------|------|------|
| `/terminals/auth/register` | POST | 公开 | 终端注册 |
| `/terminals/auth/login` | POST | 公开 | 终端登录 |
| `/terminals` | GET | MANAGER/OPERATOR/EDITOR | 获取所有终端 |
| `/terminals/page` | GET | MANAGER/OPERATOR/EDITOR | 分页查询 |
| `/terminals/{serialNo}` | GET | MANAGER/OPERATOR/EDITOR | 获取指定终端 |
| `/terminals` | POST | MANAGER/OPERATOR | 创建终端 |
| `/terminals/{serialNo}` | PUT | MANAGER/OPERATOR | 更新终端 |
| `/terminals/{serialNo}` | DELETE | MANAGER | 删除终端 |
| `/terminals/{serialNo}/heartbeat` | POST | 公开 | 更新心跳 |
| `/terminals/online` | GET | MANAGER/OPERATOR/EDITOR | 获取在线终端 |
| `/terminals/offline` | GET | MANAGER/OPERATOR/EDITOR | 获取离线终端 |
| `/terminals/group/{groupId}` | GET | MANAGER/OPERATOR/EDITOR | 根据组查询 |
| `/terminals/groups` | POST | MANAGER/OPERATOR | 创建终端组 |
| `/terminals/groups` | GET | MANAGER/OPERATOR/EDITOR | 获取所有组 |
| `/terminals/groups/root` | GET | MANAGER/OPERATOR/EDITOR | 获取根组 |
| `/terminals/groups/{id}` | GET | MANAGER/OPERATOR/EDITOR | 获取指定组 |
| `/terminals/groups/{id}` | PUT | MANAGER/OPERATOR | 更新组 |
| `/terminals/groups/{id}` | DELETE | MANAGER | 删除组 |

### 指令模块

| API端点 | 方法 | 权限 | 说明 |
|---------|------|------|------|
| `/commands/types` | GET | 公开 | 获取指令类型 |
| `/commands` | POST | MANAGER/OPERATOR/EDITOR | 创建指令 ✅ |
| `/commands` | GET | MANAGER/OPERATOR/EDITOR | 获取所有指令 |
| `/commands/page` | GET | MANAGER/OPERATOR/EDITOR | 分页查询 |
| `/commands/{id}` | GET | MANAGER/OPERATOR/EDITOR | 获取指定指令 |
| `/commands/terminal/{terminalId}` | GET | MANAGER/OPERATOR/EDITOR | 根据终端查询 |
| `/commands/pending` | GET | MANAGER/OPERATOR/EDITOR | 获取待执行指令 |
| `/commands/terminal/{terminalId}/pending` | GET | MANAGER/OPERATOR/EDITOR | 终端待执行指令 |
| `/commands/{id}/execute` | **POST** | MANAGER/OPERATOR | 执行指令 ✅ |
| `/commands/{id}/cancel` | **POST** | MANAGER/OPERATOR | 取消指令 ✅ |
| `/commands/{id}` | DELETE | MANAGER | 删除指令 |
| `/commands/{id}/result` | GET | MANAGER/OPERATOR/EDITOR | 获取执行结果 |
| `/commands/results` | GET | MANAGER/OPERATOR | 获取所有结果 |

---

## 📝 关键数据格式

### 用户登录请求
```json
{
  "log": "admin",           // 用户名或邮箱
  "pwd": "docker123456"     // 密码
}
```

### 创建指令请求
```json
{
  "terminalId": 1,    // 终端ID（必填）
  "cmdNum": 0,        // 指令类型编号（必填）
  "value": 128        // 指令参数值（可选，类型根据指令而定）
}
```

### 重置密码请求
```json
{
  "newPassword": "NewPassword123"
}
```

---

## 🔄 批量操作说明

**注意**: 后端Controller中没有实现批量执行/取消指令的端点。

如需批量操作，前端需要：
1. 遍历指令ID数组
2. 逐个调用 `POST /commands/{id}/execute`
3. 或者请后端添加批量执行端点

---

## ✅ 验证清单

- [x] 用户登录字段：log, pwd
- [x] 重置密码方法：POST
- [x] 切换状态方法：POST
- [x] 创建指令字段：terminalId, cmdNum, value
- [x] 执行指令端点：/commands/{id}/execute
- [x] 取消指令端点：/commands/{id}/cancel

---

**更新时间**: 2025-11-05  
**维护者**: CloudControl Team

