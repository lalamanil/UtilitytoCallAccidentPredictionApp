package com.accident.detection.client.app.model;
/*
 * @Author ANIL LALAM
 */

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class BatchInferenceResponseModel {

	@JsonProperty("instance")
	private Instance instance;

	@JsonProperty("prediction")
	private Prediction prediction;

	public Instance getInstance() {
		return instance;
	}

	public void setInstance(Instance instance) {
		this.instance = instance;
	}

	public Prediction getPrediction() {
		return prediction;
	}

	public void setPrediction(Prediction prediction) {
		this.prediction = prediction;
	}

}
