package com.handheld.uhfrdemo;


import java.util.ArrayList;
import java.util.List;

public class ProductDataModel {

	private int id;
	private String product;
	private String code;
	private int count;

	private List<EpcDataModel> tags;
	public ProductDataModel(String product, String code, int count, List<EpcDataModel> tags) {
		super();
		this.product = product;
		this.code = code;
		this.count = count;
		this.tags = tags;
	}
	public ProductDataModel(String product, String code,int count) {
		super();
		this.product = product;
		this.code = code;
		this.count = 1;
	}

	public List<EpcDataModel> getTags() {
		return tags;
	}

	public void addTag(EpcDataModel tag) {
		// Check if tag already exists
		if (getTags() != null) {
			for (EpcDataModel existingTag : getTags()) {
				if (existingTag.getepc().equals(tag.getepc())) {
					return; // Tag already exists, don't add it again
				}
			}
		}
		tags = new ArrayList<>();
		tags.add(tag);
	}

	public int getTagCount() {
		return tags.size();
	}


	public ProductDataModel() {
		super();
	}

	public String getProduct() {
		return product;
	}


	public void setProduct(String product) {
		this.product = product;
	}
	
	public String getCode() {
		return code;
	}
	public void setCode(String code) {
		this.code = code;
	}
	public int getCount() {
		return count;
	}
	public void setCount(int count) {
		this.count = count;
	}
	
	@Override
	public String toString() {
		// TODO Auto-generated method stub
		return "rssi" + this.product + ",epc " + this.code;
	}

}
