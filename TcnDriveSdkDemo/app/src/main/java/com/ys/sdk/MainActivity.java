package com.ys.sdk;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.tcn.drivers.constants.TcnProtoDef;
import com.tcn.drivers.constants.TcnProtoResultDef;
import com.tcn.drivers.control.TcnDrivesAidlControl;
import com.ys.sdk.momo.MomoApiClient;
import com.ys.sdk.momo.MomoConfig;
import com.ys.sdk.momo.MomoPaymentCallback;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
	private TCNCommunicationHandler handler;
	private MomoApiClient momoApiClient;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_main);

		handler = new TCNCommunicationHandler();

		//初始化AIDL与驱动apk通讯
		TcnDrivesAidlControl.getInstance().init(handler, this);

		// MoMo: use test credentials from https://developers.momo.vn (replace with your keys)
		MomoConfig momoConfig = MomoConfig.sandbox(
				"MOMO_PARTNER_CODE",   // replace with your test partner code
				"MOMO_ACCESS_KEY",    // replace with your test access key
				"MOMO_SECRET_KEY"     // replace with your test secret key - do NOT commit
		);
		momoApiClient = new MomoApiClient(momoConfig);

		findViewById(R.id.ship_btn).setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				payWithMoMoThenShip();
			}
		});
		findViewById(R.id.ship_only_btn).setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				ship();
			}
		});
	}

	/** Pay with MoMo then ship: create payment → open deeplink → on redirect success, PaymentResultActivity calls ship(). */
	private void payWithMoMoThenShip() {
		int slot = 1;
		int cupType = 0;
		String tradeNo = String.valueOf(System.currentTimeMillis());
		String shipJson = shipInfo();
		long amountVnd = 50000L; // demo amount in VND

		PaymentResultActivity.pendingOrders.put(tradeNo, new PendingMoMoOrder(slot, cupType, shipJson, tradeNo));

		momoApiClient.createPayment(amountVnd, tradeNo, "Coffee order " + tradeNo, new MomoPaymentCallback() {
			@Override
			public void onPaymentCreated(String deeplink, String payUrl) {
				runOnUiThread(new Runnable() {
					@Override
					public void run() {
						Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(deeplink));
						intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
						try {
							startActivity(intent);
						} catch (Exception e) {
							Toast.makeText(MainActivity.this, "Cannot open MoMo: " + e.getMessage(), Toast.LENGTH_LONG).show();
						}
					}
				});
			}

			@Override
			public void onError(String message) {
				runOnUiThread(new Runnable() {
					@Override
					public void run() {
						Toast.makeText(MainActivity.this, "MoMo error: " + message, Toast.LENGTH_LONG).show();
						PaymentResultActivity.pendingOrders.remove(tradeNo);
					}
				});
			}
		});
	}

	private void actionDO() {
		//动作命令列表
		TcnDrivesAidlControl.getInstance().isCanUse(); //判断是否与驱动apk 通讯成功

		TcnDrivesAidlControl.getInstance().reqQueryMachineStatus(-1); //查询驱动板故障

		//查询机器运行状态(machineIndex -1：主柜， 1：副柜1， type：查询参数id)
		// 查看LIFT_QUERY_WORK_STATUS_STAND列表

		TcnDrivesAidlControl.getInstance().reqCleanDriveFaults(-1); //清除机器故障

		//开箱体柜门
		reqAction(1, 0, 0, 0, 0);
		//关箱体柜门
		reqAction(2, 0, 0, 0, 0);
		//开取货口小门
		reqAction(3, 0, 0, 0, 0);
		//关取货口小门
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
		//电磁阀动作 data1  1 ：高压电磁阀, 2 ：低压电磁阀, 3 ：冷水机阀,  4： 排阀1,   5： 排阀2,   6： 排阀3,   7： 排阀4,   8： 排空电磁阀
		reqAction(32, 0, 0, 0, 0);
		//取物口有杯处理
		reqAction(33, 0, 0, 0, 0);
		//水泵1测试
		reqAction(34, 0, 0, 0, 0);
		//水泵2测试
		reqAction(35, 0, 0, 0, 0);
		//取货关小门
		reqAction(36, 0, 0, 0, 0);
		//中转水箱加水
		reqAction(37, 0, 0, 0, 0);
		//填充锅炉
		reqAction(38, 0, 0, 0, 0);
		//清洗整机
		reqAction(39, 0, 0, 0, 0);
		//BIB清洗  D1:清洗水量（30 - 250 mL）, D2:通道1（1 :清洗 0： 不动作）, D3:通道1
		reqAction(40, 0, 0, 0, 0);

		ship();
	}

	//出货指令
	private void ship(){
		int slot = 1; //货道（配方号）
		int cupType = 0; //是否有杯盖  0不要  1要
		String shipMethod = ""; //支付方式
		String amount = ""; //金额
		String tradeNo = System.currentTimeMillis()+""; //订单号  自定义
		String shipJson = shipInfo(); //配方详情

		TcnDrivesAidlControl.getInstance().ship(slot, cupType, shipMethod,amount, tradeNo, shipJson);
	}


	private List<ShipTestBean> list = new ArrayList<>();
	private String shipInfo(){
		list.clear();
		/* 现磨咖啡机有6个料盒 BoxNum为0-5        桌面咖啡机有3个料盒 BoxNum为0-2   其他为特殊料盒不允许修改
		*
		* 注：咖啡机固定 BoxNum = 6 为咖啡豆
		*               BoxNum = 7 为水
		* 				BoxNum = 8 为冰块
		*
		*
		*	桌面咖啡机固定 BoxNum = 3 为咖啡豆
		*                BoxNum = 4 为水
		*
		*
		*  其他料盒 可以是糖、牛奶、可可粉 等，可根据客户需求自行搭配 配方数据，料盒的设定根据机器料盒实际情况来进行处理，例如：
		* */

		//定义1号料盒为糖，用粉量21  水量31   搅拌速度 100  温度：热
		ShipTestBean shipTestBean = new ShipTestBean();
		shipTestBean.setBoxName("糖");
		shipTestBean.setBoxNum(0);
		shipTestBean.setHeat2Ice(1);
		shipTestBean.setMaterialInputNum(21);
		shipTestBean.setSpeedInputNum(100);
		shipTestBean.setWaterInputNum(31);
		list.add(shipTestBean);


		//定义咖啡豆，用粉量10  水量50   搅拌速度 100
		ShipTestBean shipTestBean2 = new ShipTestBean();
		shipTestBean2.setBoxName("咖啡");
		shipTestBean2.setBoxNum(6);
		shipTestBean2.setMaterialInputNum(18);
		shipTestBean2.setSpeedInputNum(100);
		shipTestBean2.setWaterInputNum(50);
		list.add(shipTestBean2);

//		//定义咖啡豆，用粉量10  水量50  其他参数都为默认即可
//		ShipTestBean shipTestBean3 = new ShipTestBean();
//		shipTestBean3.setBoxName("水");
//		shipTestBean3.setBoxNum(7);
//		shipTestBean3.setHeat2Ice(0);
//		shipTestBean3.setWaterInputNum(150);
//		list.add(shipTestBean3);

		//定义冰块，用粉量100 其他参数都为默认即可
		ShipTestBean shipTestBean4 = new ShipTestBean();
		shipTestBean4.setBoxName("冰块");
		shipTestBean4.setBoxNum(8);
		shipTestBean4.setMaterialInputNum(25);
		list.add(shipTestBean4);


//		//定义2号料盒为牛奶，用粉量30  水量50   搅拌速度 100  温度：冷
//		ShipTestBean shipTestBean5 = new ShipTestBean();
//		shipTestBean5.setBoxName("牛奶");
//		shipTestBean5.setBoxNum(2);
//		shipTestBean5.setHeat2Ice(0);
//		shipTestBean5.setMaterialInputNum(30);
//		shipTestBean5.setSpeedInputNum(100);
//		shipTestBean5.setWaterInputNum(50);
//		list.add(shipTestBean5);

		String shipJson = new Gson().toJson(list);
		return shipJson;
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
					// msg.arg1 = 0(机器空闲); msg.arg1 = 1(机器忙); msg.arg2 = 2(等待客户取货)
					//msg.arg2 机器返回的错误代码
					//msg.obj.toString(); 错误信息
					Log.d("print", "status " + msg.arg1 + " errCode " + msg.arg2 + " msg " + msg.obj);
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

				case TcnProtoDef.COMMAND_SLOTNO_QUERY_DRIVES_FAIL: //选货道，通过货道查询驱动板状态，返回失败
					// msg.arg1 货道号
					// msg.arg2 错误代码
					// msg.obj.toString(); 错误信息
					break;

				case TcnProtoDef.COMMAND_SELECT_SLOTNO: //选货道成功
					// msg.arg1 货道号
					// msg.arg2 错误代码
					// msg.obj.toString(); 错误信息
					break;
				case TcnProtoDef.COMMAND_SELECT_FAIL_DRIVES: //选货道失败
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

				case TcnProtoDef.COMMAND_SLOTNO_INFO: //货道信息
					// msg.arg1 货道号;
					// msg.arg2:故障代码
					break;
			}
		}
	}
}