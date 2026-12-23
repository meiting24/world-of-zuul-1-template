package cn.edu.whut.sept.zuul;

import java.util.Set;
import java.util.HashMap;

/**
 * 表示游戏地图中的一个房间。
 * <p>房间保存自身描述，并用方向到相邻房间的映射表示出口。</p>
 */
public class Room
{
    /** 当前房间的文字描述。 */
    private String description;
    /** 从出口方向映射到相邻房间。 */
    private HashMap<String, Room> exits;

    /**
     * 创建一个没有出口的新房间。
     *
     * @param description 房间描述
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
    }

    /**
     * 设置或更新一个方向的出口。
     *
     * @param direction 出口方向，例如 east
     * @param neighbor 该出口连接的房间
     */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    /**
     * 获取房间的简短描述。
     *
     * @return 房间描述文本
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 获取房间描述和所有可用出口组成的文本。
     *
     * @return 房间描述及出口列表
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString();
    }

    /**
     * 生成当前房间的出口列表。
     *
     * @return 以空格分隔的出口方向
     */
    private String getExitString()
    {
        String returnString = "Exits:";
        Set<String> keys = exits.keySet();
        for(String exit : keys) {
            returnString += " " + exit;
        }
        return returnString;
    }

    /**
     * 查找指定方向的相邻房间。
     *
     * @param direction 要查询的出口方向
     * @return 相邻房间；该方向没有出口时返回 {@code null}
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }
}


