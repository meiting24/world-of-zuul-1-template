# 软件工程实践一报告

## 1. 原版工程结构分析

本项目是一个基于 Java 的文本冒险游戏。玩家通过输入命令在校园地图中的房间之间移动。程序使用六个主要类组织入口、游戏流程、命令解析和地图信息。

| 类 | 职责 |
| --- | --- |
| `Main` | 程序入口。创建 `Game` 对象并调用 `play()` 启动游戏。 |
| `Game` | 游戏控制器。创建并连接房间、保存当前房间、显示欢迎信息，并在主循环中处理用户命令。 |
| `Room` | 表示一个房间。保存房间描述和方向到相邻房间的出口映射，并提供房间描述和出口查询。 |
| `Parser` | 从标准输入读取一行文本，将其拆成命令词和第二个单词，并交给 `CommandWords` 检查命令词。 |
| `Command` | 保存解析得到的命令词和第二个单词；提供判断未知命令及是否含第二个单词的方法。 |
| `CommandWords` | 保存有效命令列表，判断命令词是否有效，并显示可用命令。 |

### 1.1 UML 类图

```mermaid
classDiagram
    class Main {
        +main(String[] args) void
    }
    class Game {
        -Parser parser
        -Room currentRoom
        +Game()
        +play() void
        -processCommand(Command) boolean
        -createRooms() void
    }
    class Room {
        -String description
        -HashMap~String, Room~ exits
        +Room(String description)
        +setExit(String direction, Room neighbor) void
        +getShortDescription() String
        +getLongDescription() String
        +getExit(String direction) Room
    }
    class Parser {
        -CommandWords commands
        -Scanner reader
        +Parser()
        +getCommand() Command
        +showCommands() void
    }
    class Command {
        -String commandWord
        -String secondWord
        +Command(String firstWord, String secondWord)
        +getCommandWord() String
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
    }
    class CommandWords {
        -String[] validCommands
        +isCommand(String) boolean
        +showAll() void
    }

    Main ..> Game : creates and starts
    Game --> Parser : owns
    Game --> Room : tracks current room
    Game ..> Command : processes
    Parser --> CommandWords : validates command word
    Parser ..> Command : creates
    Room --> "0..*" Room : exits lead to
```

### 1.2 命令执行流程

以玩家输入 `go east` 为例：

1. `Main.main()` 创建 `Game`，并调用 `Game.play()`。
2. `Game.play()` 从 `Parser.getCommand()` 获取一条命令。
3. `Parser` 读取整行输入，拆出 `go` 和 `east`，再通过 `CommandWords.isCommand()` 检查 `go` 是否有效。
4. `Parser` 创建并返回包含两个单词的 `Command` 对象。
5. `Game.processCommand()` 读取命令词并分派到移动处理逻辑。
6. `Game` 从当前 `Room` 查询 `east` 出口；如果出口存在，就把 `currentRoom` 更新为相邻房间并显示房间描述和出口。

原版运行记录：使用 JDK 21 编译 `src/cn/edu/whut/sept/zuul/Main.java` 后启动程序；输入 `help`、`go east`、`go west` 和 `quit`，分别验证帮助、进入阶梯教室、返回校门和正常退出。

## 2. 设计改进与功能扩充

### 2.1 命令分派改进

原版 `Game.processCommand()` 使用连续的 `if/else` 判断命令词。新增命令时需要继续修改这个方法，命令识别列表和执行分支也分别维护，容易出现某个命令能通过解析却没有对应处理逻辑的情况。

本批将执行逻辑注册到 `Game` 的处理器映射中。注册命令时，同时把命令词加入 `CommandWords`；`Parser` 使用这份集合校验输入，帮助信息也从同一集合读取。`processCommand()` 只需按命令词查找并调用处理器。添加命令时，集中注册命令词和处理器即可。

当前保留 `go`、`quit`、`help` 三个原版命令。处理器返回是否结束游戏，移动和帮助返回 `false`，成功退出返回 `true`。

### 2.2 回归测试

新增 `test/cn/edu/whut/sept/zuul/ZuulTests.java`，以 JDK 自带的断言检查房间出口、命令词注册、输入解析及游戏命令行为。测试覆盖有效移动、无效方向、未知命令、帮助输出、带参数的 `quit` 和正常退出。

在项目根目录使用 JDK 21 复现：

```cmd
javac -encoding UTF-8 -d out -sourcepath src test\cn\edu\whut\sept\zuul\ZuulTests.java
java -ea -cp out cn.edu.whut.sept.zuul.ZuulTests
```

通过时输出 `All Zuul tests passed.`

### 2.3 房间物品和 look 命令

新增不可变的 `Item` 类型，保存名称、描述和以千克为单位的重量。每个 `Room` 保存自己的物品列表，并提供只读列表及重量合计。校门房间放置校园地图和黄铜钥匙；阶梯教室保留为空房间。

新增 `look` 命令并接入统一命令注册表。该命令显示当前房间描述、出口、房间物品和每件物品重量；房间为空时显示 `Items: none`。回归测试检查多物品、重量合计、只读列表、起点物品以及空房间提示。

### 2.4 连续返回 back 命令

新增房间历史双端队列。每次移动成功后，将移动前的房间放入队首；移动失败时不修改历史。`back` 从队首取出房间并返回，因此可以连续退回多步。没有历史记录或 `back` 带有额外参数时，程序输出提示并保持游戏运行。

回归测试覆盖从校门经实验室到办公室后连续返回、历史耗尽、无效移动以及带参数的 `back`。

### 2.5 随机传送房间

新增 `TransportRoom`，保存普通房间候选落点。校门增加 `up` 出口；进入传送入口后，程序随机选择阶梯教室、实验室或办公室，并显示实际落点。移动历史只记录传送前的房间，因此一次 `back` 可直接回到校门。

测试通过注入落点索引选择器，分别验证候选列表中的首尾落点、落点提示，以及传送后一次返回校门。

## 3. 开发过程与提交记录

### 3.1 复现步骤

使用 JDK 21，在项目根目录执行以下命令编译游戏、编译测试并运行回归用例：

```cmd
javac -encoding UTF-8 -d out\final-check -sourcepath src src\cn\edu\whut\sept\zuul\Main.java
javac -encoding UTF-8 -d out\final-check -sourcepath src test\cn\edu\whut\sept\zuul\ZuulTests.java
java -ea -cp out\final-check cn.edu.whut.sept.zuul.ZuulTests
java -cp out\final-check cn.edu.whut.sept.zuul.Main
```

回归测试通过时输出 `All Zuul tests passed.`。游戏手动验收路线如下：

| 功能 | 输入路线 | 预期结果 |
| --- | --- | --- |
| 原版移动 | `help`、`go east`、`go west`、`quit` | 显示帮助、进入阶梯教室、返回校门并退出 |
| 房间物品 | `look`、`go east`、`look` | 校门显示两件物品和重量；阶梯教室显示 `Items: none` |
| 连续返回 | `go south`、`go east`、`back`、`back`、`back` | 到达办公室，返回实验室和校门，最后提示没有上一间房 |
| 随机传送 | `go up`、`look`、`back` | 显示候选房间之一的实际落点，查看该处信息后一步返回校门 |

### 3.2 分批提交记录

| 批次 | 提交号 | 提交说明 |
| --- | --- | --- |
| 1 | `718cdf8` | `docs: 添加原版工程 UML 类图` |
| 2 | `4fbe996` | `docs: 补充原版源码 Javadoc 注释` |
| 3 | `3a3bf3f` | `refactor: 重构命令分派并添加回归测试` |
| 4 | `c570e29` | `feat: 添加房间物品和 look 命令` |
| 5 | `6121d8b` | `feat: 添加连续返回 back 命令` |
| 6 | `5735174` | `feat: 添加随机传送房间` |

最终报告通过第 7 批提交。完整提交历史可在 GitHub 仓库的 `master` 分支查看。
