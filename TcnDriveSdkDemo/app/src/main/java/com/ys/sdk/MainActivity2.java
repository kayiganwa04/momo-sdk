package com.ys.sdk;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.tcn.drivers.constants.TcnProtoDef;
import com.tcn.drivers.constants.TcnProtoResultDef;
import com.tcn.drivers.control.TcnDrivesAidlControl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class MainActivity2 extends AppCompatActivity {
	private TCNCommunicationHandler handler;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_main);
		handler = new TCNCommunicationHandler();
		//初始化AIDL与驱动apk通讯
		TcnDrivesAidlControl.getInstance().init(handler, this);
	}

	private void actionDO() {
		//动作命令列表
		TcnDrivesAidlControl.getInstance().isCanUse(); //判断是否与驱动apk 通讯成功
		TcnDrivesAidlControl.getInstance().reqQueryMachineStatus(-1); //查询驱动板故障
		//查询机器运行状态(machineIndex -1：主柜， 1：副柜1， type：查询参数id)
		// 查看LIFT_QUERY_WORK_STATUS_STAND列表
		TcnDrivesAidlControl.getInstance().reqCleanDriveFaults(-1); //清除机器故障
		//开箱体小门
		reqAction(1, 0, 0, 0, 0);
		//关箱体小门
		reqAction(2, 0, 0, 0, 0);
		//开取货小门
		reqAction(3, 0, 0, 0, 0);
		//关取货小门
		reqAction(4, 0, 0, 0, 0);
		//搅拌器搅拌 data1 1~3号 ，data2传0 data3传时间1~200 单位0.1s
		reqAction(5, 0, 0, 0, 0);
		//料盒出料测试 data1 1~6号 ，data2传0 data3传时间1~200s 单位0.1s
		reqAction(6, 0, 0, 0, 0);
		//研磨器研磨 data1传时间(1~200) 单位0.1s
		reqAction(7, 0, 0, 0, 0);
		//饮料嘴前移
		reqAction(8, 0, 0, 0, 0);
		//饮料嘴后移
		reqAction(9, 0, 0, 0, 0);
		//咖啡冲泡器顶部
		reqAction(10, 0, 0, 0, 0);
		//咖啡冲泡器底部
		reqAction(11, 0, 0, 0, 0);
		//咖啡冲泡器接粉处
		reqAction(12, 0, 0, 0, 0);
		//咖啡冲泡器复位
		reqAction(13, 0, 0, 0, 0);
		//咖啡冲泡器出水
		reqAction(14, 0, 0, 0, 0);
		//排阀出水 data1传1~4排阀
		reqAction(15, 0, 0, 0, 0);
		//冷水机出水
		reqAction(16, 0, 0, 0, 0);
		//咖啡展示旋转启动
		reqAction(17, 0, 0, 0, 0);
		//咖啡展示旋转停止
		reqAction(18, 0, 0, 0, 0);
		//锅炉加热
		reqAction(19, 0, 0, 0, 0);
		//清洗  data1 0：咖啡冲泡器1：搅拌器1  2：搅拌器2  3：搅拌器3
		reqAction(20, 0, 0, 0, 0);
		//落杯测试
		reqAction(21, 0, 0, 0, 0);
		//落盖测试
		reqAction(22, 0, 0, 0, 0);
		//转动杯筒
		reqAction(23, 0, 0, 0, 0);
		//开取物口灯
		reqAction(24, 0, 0, 0, 0);
		//关取物口灯
		reqAction(25, 0, 0, 0, 0);
		//大门流水灯 data1 1模式一  2模式二 3模式三
		reqAction(26, 0, 0, 0, 0);
		//开箱体照明灯
		reqAction(27, 0, 0, 0, 0);
		//关箱体照明灯
		reqAction(28, 0, 0, 0, 0);
		//启动紫外杀毒 data1 1~20 单位分钟
		reqAction(29, 0, 0, 0, 0);
		//取物口有杯处理
		reqAction(30, 0, 0, 0, 0);
		//清空水箱
		reqAction(31, 0, 0, 0, 0);
		//出水测试   d2传毫升 不要大于255
		reqAction(37, 0, 0, 0, 0);
		//填充锅炉
		reqAction(38, 0, 0, 0, 0);
		//自动清洗
		reqAction(39, 0, 0, 0, 0);
		//制作产品
		ship(true);
		TcnDrivesAidlControl.getInstance().reqSetParameters(1,1,1,-1,-1,-1,null);
	}

	/**
	 * @param isCover 是否需要杯盖
	 */
	private void ship(boolean isCover) {
		List<HashMap> a = new ArrayList();
		//这里是配方，最大可以进行7种搭配。但是需要根据实际情况进行搭配。 相关参数在generateJson
		HashMap<String, Integer> stringObjectHashMap =
				generateJson(0, 0, 45, 38, 0, 30, 5);
		HashMap<String, Integer> stringObjectHashMap01 =
				generateJson(1, 100, 150, 0, 0, 30, 0);
		//这里代表顺序 哪个先放进去 就先进行出哪个
		a.add(stringObjectHashMap);
		a.add(stringObjectHashMap01);
		String s = generateFormula(a);
		shipTest(isCover, s);
	}

	private void shipTest(boolean isCover, String json) {
		TcnDrivesAidlControl.getInstance().ship(isCover ? 1 : 2, 0,
				"255", "0.01", System.currentTimeMillis() + "", json);
	}

	private Gson gson = new Gson();

	private String generateFormula(List<HashMap> hashMaps) {
		return gson.toJson(hashMaps);
	}


	/**
	 * 料盒 配方
	 *
	 * @param d1   料盒 01-06          当参数为0就代表咖啡 后面的参数也对应的改变       咖啡 0
	 * @param d2   出水间隔 0~255 单位0.1s                     出水间隔 0~255 单位0.1s
	 * @param d3d4 水量H 料盒出水量 ： 10 - 500 mL           咖啡冲泡器水量  (30-100)NmL
	 * @param d5   料盒下料时间 ：5-255 (0.1S)                    研磨器运行时间  单位0.1秒
	 * @param d6   出料马达速度 50-100                            备用
	 * @param d7   搅拌马达速度 50-100                      预冲泡水量 （10 -100mL）
	 * @param d8   冷热水选择 0:冷饮 1：热饮                  预泡时间   （1-5）秒
	 * @return
	 */
	private static HashMap<String, Integer> generateJson(int d1, int d2, int d3d4,
														 int d5,
														 int d6,
														 int d7,
														 int d8) {//盖子
		HashMap<String, Integer> hashMap = new HashMap<>();//粉料
		hashMap.put("d1", d1);//咖啡重量
		hashMap.put("d2", d2);
		hashMap.put("d3d4", d3d4);
		hashMap.put("d5", d5);
		hashMap.put("d6", d6);
		hashMap.put("d7", d7);
		hashMap.put("d8", d8);
		return hashMap;
	}

	public void test(View view) {
		Log.e("print", "sdk" + TcnDrivesAidlControl.getInstance().isCanUse());
		Toast.makeText(this, "isUse" + TcnDrivesAidlControl.getInstance().isCanUse()
				, Toast.LENGTH_LONG).show();
	}

	private void reqAction(int actionType, int data1, int data2, int data3, int data4) {
		TcnDrivesAidlControl.getInstance().reqActionDo(0, actionType, data1, data2, data3, data4, null);
	}


	//驱动apk 返回消息
	private class TCNCommunicationHandler extends Handler {
		@Override
		public void handleMessage(@NonNull Message msg) {
			super.handleMessage(msg);
			switch (msg.what) {
				case TcnProtoDef.CMD_QUERY_PARAMETERS: //查询参数返回结果
					// msg.arg1:查询地址
					// msg.arg2：查询所得的值
					if (msg.arg1 == 1) {
						//当地址为1的时候，是安卓定时向驱动板获取相关状态，此状态会解析成json数据 需要获取msg.obj
						String json = (String) msg.obj;
						//{"mTemp0":170,温度
						// "isPickLight":true,取杯口光检
						// "isHandLight":false,防夹手光检
						// "iDropState":true,落杯器光检
						// "isDoorState":false,大门开关
						// "isBeanState":true,咖啡豆盒光检
						// "isTransitState":false,中转水箱
						// "isWaterState":true,废水桶检测
						// "iCover":false}落盖器光检
					} else {

					}
					break;
				case TcnProtoDef.CMD_QUERY_STATUS_DRIVES:  //查询驱动板状态
					// msg.arg1 机器当前状态 根据状态表 展示对应
					//msg.arg2 机器返回的错误代码 为0就是没有故障
					//msg.obj.toString(); 错误信息
					break;
				case TcnProtoDef.CMD_CLEAN_FAULTS_DRIVES: //清理故障状态
					// msg.arg1 = 0(机器空闲); msg.arg1 = 1(机器忙); msg.arg1 = 2(等待取货);
					// msg.arg2:故障代码
					// (String) msg.obj:故障信息
					break;
				case TcnProtoDef.CMD_INITED_DRIVES: //查询驱动板信息
					// msg.arg1 驱动类型
					// msg.arg2 个主板控制多少个柜子
					// msg.obj.toString(); 版本号
					break;
				case TcnProtoResultDef.SHIP_SHIPING: //出货中
					// msg.arg1 货道号
					// msg.arg2 错误代码
					// msg.obj.toString(); 错误信息
					break;
				case TcnProtoResultDef.SHIP_SUCCESS: //出货成功
					// msg.arg1 货道号
					// msg.arg2 错误代码
					// msg.obj.toString(); 错误信息
					break;

				case TcnProtoResultDef.SHIP_FAIL: //出货失败
					// msg.arg1 货道号
					// msg.arg2 错误代码
					// msg.obj.toString(); 错误信息
					break;
				case TcnProtoDef.CMD_QUERY_WORK_STATUS: //查询机器运行状态
					// msg.arg1 查询命令的地址id
					// msg.obj.toString() 机器返回的相应版本信息
					break;

				case TcnProtoDef.CMD_TEST_SLOT:  //测试出货
					// msg.arg1 货道号
					//msg.arg2 返回的错误代码
					//(Integer) msg.obj = 1; 出货中; 2 出货成功; 3 出货失败
					break;

				case TcnProtoDef.COMMAND_SLOTNO_QUERY_DRIVES_SUCCESS: //选货道，通过货道查询驱动板状态，返回成功
					// msg.arg1 货道号
					// msg.arg2 错误代码
					// msg.obj.toString(); 错误信息
					break;

				case TcnProtoDef.CMD_SET_PARAMETERS_DRIVES: //设置参数返回结果
					// msg.arg1:地址
					// msg.arg2:故障代码
					// (String) msg.obj:设置之后返回的值
					break;

				case TcnProtoDef.CMD_ACTION_DO_DRIVES: //机器动作执行状态
					// msg.arg1 = 0(动作开始); msg.arg1 = 1(动作结束);
					//msg.obj.toString(); 动作返回信息
					break;

			}
		}
	}
}