# 制冰咖啡机 SDK 项目 (Ice Coffee Machine SDK)

**项目名称**: 现磨咖啡机 & 制冰咖啡机 (Fresh-grind coffee machine & ice coffee machine)  
**日期**: 2024-11-01

---

## 项目概述

这是一个 **Android SDK 演示项目**，用于通过 AIDL（Android Interface Definition Language）与 **制冰/现磨咖啡机** 的驱动 APK 通信。您的应用（Demo）作为**客户端**，绑定到设备上已安装的 **驱动服务 APK**（`com.tcn.drivers`），从而控制咖啡机的各种动作、查询状态和出货。

---

## 项目结构

```
现磨咖啡机&制冰咖啡机-20241101/
├── TcnDriveSdkDemo/          # Android 演示工程（Gradle）
│   ├── app/
│   │   ├── src/main/
│   │   │   ├── aidl/         # AIDL 接口定义
│   │   │   ├── java/         # 业务与 SDK 封装
│   │   │   └── res/
│   │   └── build.gradle
│   ├── build.gradle
│   └── settings.gradle
├── YsDrive_COFFEE_00_V01.01.20241123.02.apk   # 驱动/咖啡机相关 APK
├── 制冰咖啡机SDK说明文档.docx                   # 中文 SDK 说明（需用 Word 打开）
├── 制冰咖啡机SDK说明文档（英译）.docx           # 英文 SDK 说明
└── README.md                 # 本说明
```

---

## 架构说明

### 1. 通信方式

- **AIDL**：您的应用通过 `BinderPool` 绑定到包名为 **`com.tcn.drivers`** 的驱动服务。
- **服务组件**：`com.tcn.drivers.aidl.TcnDrivesService`（或 Action `com.tcn.drivers.DeviceInterface`）。
- **接口**：`IDriversInterface.aidl` 定义了所有与咖啡机交互的方法。

### 2. 核心类说明

| 类/文件 | 作用 |
|--------|------|
| **TcnDrivesAidlControl** | 单例封装，对外提供所有 SDK 调用（查询、动作、出货等）。 |
| **BinderPool** | 绑定驱动 APK 的 Service，并通过 `IBinderPool` 获取 `IDriversInterface`。 |
| **IDriversInterface.aidl** | 驱动侧实现的 AIDL 接口（查询、出货、动作、参数设置等）。 |
| **IOnDriversArrivedListener.aidl** | 回调接口，驱动将状态、出货结果等通过 Handler 转回主线程。 |
| **TcnProtoDef** | 协议常量（如命令类型、状态码、咖啡机/制冰机相关命令）。 |
| **TcnProtoResultDef** | 出货结果等结果码。 |
| **ShipTestBean** | 出货配方中单个料盒的数据（料盒号、粉量、水量、搅拌速度、冷/热等）。 |

### 3. 主要能力概览

- **连接与状态**  
  - `init(Handler, Context)`：初始化并绑定驱动服务。  
  - `isCanUse()`：是否与驱动 APK 通信成功。  
  - `reqQueryMachineStatus(machineIndex)`：查询驱动板故障。  
  - `reqQueryWorkStatus(machineIndex, type, json)`：查询机器运行状态。  
  - `reqCleanDriveFaults(machineIndex)`：清除机器故障。

- **出货**  
  - `ship(slotNo, heartTimeSeconds, shipMethod, amount, tradeNo, jsonData)`  
    - `slotNo`：货道/配方号。  
    - `heartTimeSeconds`：在 Demo 里被用作“是否要杯盖”等含义，具体以文档为准。  
    - `shipMethod` / `amount` / `tradeNo`：支付方式、金额、订单号。  
    - `jsonData`：配方 JSON，由多个 `ShipTestBean` 组成（见下）。

- **动作命令**  
  - `reqActionDo(machineIndex, actionType, data1, data2, data3, data4, jsonData)`  
  - 动作类型 1–40 等对应：开关门、搅拌、出料、研磨、饮料嘴移动、冲泡器、排阀、冷水机、落杯/落盖、灯光、紫外杀毒、电磁阀、水泵、清洗等（详见 `MainActivity.actionDO()` 注释）。

- **参数**  
  - `reqQueryParameters` / `reqSetParameters`：按地址查询或设置参数。

---

## 出货配方（ShipTestBean / shipInfo）

配方以 **JSON 数组** 形式传给 `ship(..., jsonData)`，每个元素对应一个料盒的一次使用。

### 料盒编号约定（现磨咖啡机）

| BoxNum | 含义 |
|--------|------|
| 0–5 | 普通料盒（如糖、牛奶等），现磨咖啡机共 6 个。 |
| 6 | 咖啡豆（固定） |
| 7 | 水（固定） |
| 8 | 冰块（固定） |

桌面咖啡机为 3 个料盒：0–2 为普通，3=咖啡豆，4=水；无冰块。

### ShipTestBean 字段

- **boxName**：料盒名称（如 "糖"、"咖啡"、"冰块"）。  
- **boxNum**：料盒编号（0–8 等，见上表）。  
- **waterInputNum**：用水量。  
- **materialInputNum**：用粉量。  
- **speedInputNum**：搅拌速度。  
- **heat2Ice**：0=冷，1=热（部分料盒有效）。

示例（来自 Demo）：糖(0)、咖啡豆(6)、冰块(8) 组合成一条出货配方并序列化为 JSON 传入 `ship()`。

---

## 消息回调（Handler）

驱动通过 `IOnDriversArrivedListener` 回调，再转成 **Message** 发到您传入的 **Handler**。常用 `msg.what` 包括：

- **TcnProtoDef.CMD_QUERY_PARAMETERS**：查询参数结果（如地址 1 为定时状态 JSON：温度、光检、门状态等）。  
- **TcnProtoDef.CMD_QUERY_STATUS_DRIVES**：驱动板状态（空闲/忙/等待取货、错误码）。  
- **TcnProtoDef.CMD_CLEAN_FAULTS_DRIVES**：清除故障结果。  
- **TcnProtoDef.CMD_INITED_DRIVES**：驱动板信息（类型、柜数、版本号）。  
- **TcnProtoResultDef.SHIP_SHIPING / SHIP_SUCCESS / SHIP_FAIL**：出货中/成功/失败。  
- **TcnProtoDef.CMD_ACTION_DO_DRIVES**：动作开始/结束。  
- **TcnProtoDef.CMD_QUERY_WORK_STATUS**：机器运行状态查询结果。  
- 以及选货道、货道信息、设置参数等（见 `MainActivity.TCNCommunicationHandler` 内注释）。

---

## 运行与依赖

- **Android**：minSdk 17，targetSdk 29，Gradle 构建。  
- **依赖**：AndroidX、Gson（配方 JSON）。  
- **前提**：设备上需安装并运行 **驱动 APK**（包名 `com.tcn.drivers`），否则 `bindService` 会失败，`isCanUse()` 为 false。

Demo 中“出货”按钮会调用 `ship()` 并带上示例配方；其他按钮可触发 `actionDO()` 中列出的各类动作（仅作测试用，按需注释/拆分）。

---

## 文档说明

- **制冰咖啡机SDK说明文档.docx**：中文版 SDK 说明，请使用 Microsoft Word 或兼容工具打开查看完整接口与协议说明。  
- **制冰咖啡机SDK说明文档（英译）.docx**：英文版同一说明。

本 README 根据工程内代码与注释整理，若与正式文档不一致，以 **.docx 说明文档** 为准。
