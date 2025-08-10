package com.handheld.uhfrdemo;


public class EpcDataModel {
	
	private int id;
//	private String rssi;
	private String epc;
	private int count;

	public void setepcid(int epcid) {
		this.id = epcid;
	}


	public EpcDataModel(String epc) {
		this.epc = epc;
		this.count = 1;
	}

	public EpcDataModel( String epc, int count) {
		super();
		this.epc = epc;
		this.count = count;
	}



	public EpcDataModel() {
		super();
	}
	

//	public String getrssi() {
//		return rssi;
//	}
//
//
//	public void setrssi(String rssi) {
//		this.rssi = rssi;
//	}
	
	public String getepc() {
		return epc;
	}
	public void setepc(String epc) {
		this.epc = epc;
	}
	public int getCount() {
		return count;
	}
	public void setCount(int count) {
		this.count = count;
	}
//
//	@Override
//	public String toString() {
//		// TODO Auto-generated method stub
//		return "rssi" + this.rssi + ",epc " + this.epc;
//	}

}
