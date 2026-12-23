package cn.edu.whut.sept.zuul;

import java.util.List;

/**
 * 表示进入后会将玩家随机送往候选普通房间的传送入口。
 */
public final class TransportRoom extends Room
{
    /** 进入传送入口后允许抵达的普通房间。 */
    private final List<Room> destinations;

    /**
     * 创建传送入口并设置合法落点。
     *
     * @param description 传送入口描述
     * @param destinations 可到达的普通房间，至少包含一个房间
     * @throws IllegalArgumentException 候选房间列表为空时
     */
    public TransportRoom(String description, List<Room> destinations)
    {
        super(description);
        if (destinations == null || destinations.isEmpty()) {
            throw new IllegalArgumentException("Transport room needs at least one destination");
        }
        this.destinations = List.copyOf(destinations);
    }

    /**
     * 获取合法落点数量。
     *
     * @return 候选普通房间的数量
     */
    public int getDestinationCount()
    {
        return destinations.size();
    }

    /**
     * 按索引获取传送落点。
     *
     * @param index 候选房间索引
     * @return 对应的普通房间
     * @throws IndexOutOfBoundsException 索引超出候选范围时
     */
    public Room getDestination(int index)
    {
        return destinations.get(index);
    }
}
