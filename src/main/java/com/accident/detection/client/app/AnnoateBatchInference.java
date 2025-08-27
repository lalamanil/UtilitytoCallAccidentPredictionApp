package com.accident.detection.client.app;
/*
 * @Author ANIL LALAM
 */

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import com.accident.detection.client.app.model.BatchInferenceResponseModel;
import com.accident.detection.client.app.model.Instance;
import com.accident.detection.client.app.model.Prediction;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class AnnoateBatchInference {

	public static List<BatchInferenceResponseModel> pullBoundingBoxesWhoseConfidenceisGreatedThan6(String jsonlfile) {

		InputStream inputStream = AnnoateBatchInference.class.getClassLoader().getResourceAsStream(jsonlfile);

		List<BatchInferenceResponseModel> refinedResponse = new ArrayList<BatchInferenceResponseModel>();

		if (null != inputStream) {
			ObjectMapper mapper = new ObjectMapper();
			BufferedReader br = new BufferedReader(new InputStreamReader(inputStream));
			String line;
			try {
				while ((line = br.readLine()) != null) {
					JsonNode jsonNode = mapper.readTree(line);
					if (null != jsonNode) {
						String jsonline = jsonNode.toString();
						BatchInferenceResponseModel batchInferenceResponseModel = mapper.readValue(jsonline,
								new TypeReference<BatchInferenceResponseModel>() {
								});
						boolean accidentFound = Boolean.FALSE;
						if (null != batchInferenceResponseModel) {
							BatchInferenceResponseModel refined = new BatchInferenceResponseModel();
							// instance
							Instance instance = new Instance();
							instance.setContent(batchInferenceResponseModel.getInstance().getContent());
							refined.setInstance(instance);
							Prediction refinedprediction = new Prediction();
							refinedprediction.setDisplayNames(new ArrayList<String>());
							refinedprediction.setConfidences(new ArrayList<Double>());
							refinedprediction.setBboxes(new ArrayList<List<Double>>());
							refined.setPrediction(refinedprediction);
							Prediction prediction = batchInferenceResponseModel.getPrediction();
							if (null != prediction) {
								List<String> displayNameList = prediction.getDisplayNames();
								if (null != displayNameList && !displayNameList.isEmpty()) {
									for (int i = 0; i < displayNameList.size(); i++) {
										if ("Accident".equalsIgnoreCase(displayNameList.get(i))) {
											if (prediction.getConfidences().get(i) >= 0.6) {
												accidentFound = Boolean.TRUE;
												refined.getPrediction().getDisplayNames()
														.add(prediction.getDisplayNames().get(i));
												refined.getPrediction().getConfidences()
														.add(prediction.getConfidences().get(i));
												refined.getPrediction().getBboxes().add(prediction.getBboxes().get(i));
											}

										}

									}

								}

							}

							if (accidentFound) {
								refinedResponse.add(refined);
							}
						} else {
							System.out.println("batchInferenceResponseModel is null..");
						}
					} else {
						System.out.println("jsonNode is null");
					}

				}

			} catch (JsonMappingException e) {
				// TODO: handle exception
				e.printStackTrace();
			} catch (JsonProcessingException e) {
				// TODO: handle exception
				e.printStackTrace();
			} catch (IOException e) {
				// TODO: handle exception
				e.printStackTrace();
			}

		} else {
			System.out.println("inputstream is null");
		}

		return refinedResponse;

	}

	public static void insertConfidenceScore(String imagepath, BatchInferenceResponseModel model) {

		try {
			File imageFile = new File(imagepath);
			BufferedImage img = ImageIO.read(imageFile);
			int width = img.getWidth();
			int height = img.getHeight();
			System.out.println("width:" + width + " height:" + height);
			List<Double> confidenceList = model.getPrediction().getConfidences();
			double maxConfidence = 0;
			for (Double confidence : confidenceList) {
				if (confidence > maxConfidence) {
					maxConfidence = confidence;
				}
			}

			Graphics2D g = img.createGraphics();
			g.setColor(Color.RED);
			g.setStroke(new BasicStroke(3));
			g.setFont(new Font("Arial", Font.BOLD, 30));
			String textLength = "Accident Prediction with Confidence Score" + " (" + String.format("%.2f", maxConfidence) + ")";
			g.drawString(textLength, width - textLength.length() - 900, 25);
			g.dispose();
			// save annotated image
			ImageIO.write(img, "jpg", new File(imagepath));

			System.out.println("Saved annotated image with bounding boxes:" + imagepath);

		} catch (IOException e) {
			// TODO: handle exception
			e.printStackTrace();
		}

	}



	public static void saveBatchInferenceImagesToLocalMachineAndAnnotate(String jsonlfile) {
		List<BatchInferenceResponseModel> refinedResponse = pullBoundingBoxesWhoseConfidenceisGreatedThan6(jsonlfile);
		for (BatchInferenceResponseModel model : refinedResponse) {

			printRefinedInference(model);
			String[] bucketObjectName = model.getInstance().getContent().substring(5).split("/");
			String bucketName = bucketObjectName[0];
			String objectName = bucketObjectName[1] + "/" + bucketObjectName[2];
			String imagepath = GCSUtilty.readReadBatchInferenceFrameFromBucket(bucketName, objectName);
			System.out.println(imagepath);
			// drawBoudingBoxes(imagepath, model);
			insertConfidenceScore(imagepath, model);

		}
	}

	public static void printRefinedInference(BatchInferenceResponseModel model) {

		try {
			ObjectMapper mapper = new ObjectMapper();
			System.out.println(mapper.writeValueAsString(model));
		} catch (JsonMappingException e) {
			// TODO: handle exception
			e.printStackTrace();
		} catch (JsonProcessingException e) {
			// TODO: handle exception
			e.printStackTrace();
		}

	}

	public static void main(String[] args) {
		saveBatchInferenceImagesToLocalMachineAndAnnotate(
				"prediction-accident-detection-dataset-2025-08-27T21_17_14.793503Z_predictions_00001 (1).jsonl");
	}

}
