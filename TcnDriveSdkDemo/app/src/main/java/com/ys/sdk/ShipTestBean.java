package com.ys.sdk;


public class ShipTestBean {

    private String boxName = null; //料盒名称
    private int boxNum = -1; //料盒编号
    private int waterInputNum = 50;//用水量
    private int materialInputNum = 10;//用粉量
    private int speedInputNum = 100; //搅拌速度
    private int heat2Ice = 1;//0是冷 1是热

    public String getBoxName() {
        return boxName == null ? "" : boxName;
    }

    public void setBoxName(String boxName) {
        this.boxName = boxName;
    }

    public int getBoxNum() {
        return boxNum;
    }

    public void setBoxNum(int boxNum) {
        this.boxNum = boxNum;
    }

    public int getWaterInputNum() {
        return waterInputNum;
    }

    public void setWaterInputNum(int waterInputNum) {
        this.waterInputNum = waterInputNum;
    }

    public int getMaterialInputNum() {
        return materialInputNum;
    }

    public void setMaterialInputNum(int materialInputNum) {
        this.materialInputNum = materialInputNum;
    }

    public int getSpeedInputNum() {
        return speedInputNum;
    }

    public void setSpeedInputNum(int speedInputNum) {
        this.speedInputNum = speedInputNum;
    }

    public int getHeat2Ice() {
        return heat2Ice;
    }

    public void setHeat2Ice(int heat2Ice) {
        this.heat2Ice = heat2Ice;
    }

    @Override
    public String toString() {
        return "ShipTestBean{" +
                "boxName='" + boxName + '\'' +
                ", boxNum=" + boxNum +
                ", waterInputNum=" + waterInputNum +
                ", materialInputNum=" + materialInputNum +
                ", speedInputNum=" + speedInputNum +
                ", heat2Ice=" + heat2Ice +
                '}';
    }
}
