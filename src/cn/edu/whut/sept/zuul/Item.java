package cn.edu.whut.sept.zuul;

/**
 * 表示可放置在房间中的物品。
 * <p>物品名称、描述和重量在创建后保持不变。</p>
 */
public final class Item
{
    /** 物品名称。 */
    private final String name;
    /** 物品描述。 */
    private final String description;
    /** 物品重量，单位为千克。 */
    private final double weightKg;

    /**
     * 创建房间物品。
     *
     * @param name 物品名称
     * @param description 物品描述
     * @param weightKg 物品重量，单位为千克
     * @throws IllegalArgumentException 名称或描述为空，或重量小于零、非有限值时
     */
    public Item(String name, String description, double weightKg)
    {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Item name must not be blank");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Item description must not be blank");
        }
        if (!Double.isFinite(weightKg) || weightKg < 0) {
            throw new IllegalArgumentException("Item weight must be a finite non-negative value");
        }
        this.name = name;
        this.description = description;
        this.weightKg = weightKg;
    }

    /**
     * 获取物品名称。
     *
     * @return 物品名称
     */
    public String getName()
    {
        return name;
    }

    /**
     * 获取物品描述。
     *
     * @return 物品描述
     */
    public String getDescription()
    {
        return description;
    }

    /**
     * 获取物品重量。
     *
     * @return 物品重量，单位为千克
     */
    public double getWeightKg()
    {
        return weightKg;
    }
}
