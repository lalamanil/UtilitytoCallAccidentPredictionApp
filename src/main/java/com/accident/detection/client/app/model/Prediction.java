package com.accident.detection.client.app.model;
/*
 * @Author ANIL LALAM
 */

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Prediction {

	@JsonProperty("ids")
	private List<String> ids;

	@JsonProperty("displayNames")
	private List<String> displayNames;

	@JsonProperty("confidences")
	private List<Double> confidences;

	@JsonProperty("bboxes")
	private List<List<Double>> bboxes;

	public List<String> getIds() {
		return ids;
	}

	public void setIds(List<String> ids) {
		this.ids = ids;
	}

	public List<String> getDisplayNames() {
		return displayNames;
	}

	public void setDisplayNames(List<String> displayNames) {
		this.displayNames = displayNames;
	}

	public List<Double> getConfidences() {
		return confidences;
	}

	public void setConfidences(List<Double> confidences) {
		this.confidences = confidences;
	}

	public List<List<Double>> getBboxes() {
		return bboxes;
	}

	public void setBboxes(List<List<Double>> bboxes) {
		this.bboxes = bboxes;
	}

}
