package com.bajajfinserv.Qualifier1;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.BodyInserters;
import org.json.JSONObject;

@SpringBootApplication
public class Qualifier1Application implements CommandLineRunner {

	public static void main(String[] args) {
		SpringApplication.run(Qualifier1Application.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		WebClient webClient = WebClient.create();
		JSONObject requestBody = new JSONObject();
		requestBody.put("name", "Naveen Hegde");
		requestBody.put("regNo", "112215122");
		requestBody.put("email", "your_email@example.com");
		String response = webClient.post()
				.uri("https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA")
				.contentType(MediaType.APPLICATION_JSON)
				.body(BodyInserters.fromValue(requestBody.toString()))
				.retrieve()
				.bodyToMono(String.class)
				.block();
		JSONObject jsonResponse = new JSONObject(response);
		String webhookUrl = jsonResponse.getString("webhook");
		String accessToken = jsonResponse.getString("accessToken");
		System.out.println("Webhook URL: " + webhookUrl);
		System.out.println("Access Token: " + accessToken);
		int lastTwoDigits = Integer.parseInt("112215122".substring("112215122".length() - 2));
		String questionUrl = (lastTwoDigits % 2 == 0)
				? "https://drive.google.com/file/d/143MR5cLFhINeHtzWJ5rHnEWjjJuM9JX/view"
				: "https://drive.google.com/file/d/1IeSl6l6KoSqAFjRhIT9tED1Ctoz-Gjcv/view";

		System.out.println("Open your question: " + questionUrl);
		String finalSQLQuery = "SELECT \n" +
				"    e1.EMP_ID,\n" +
				"    e1.FIRST_NAME,\n" +
				"    e1.LAST_NAME,\n" +
				"    d.DEPARTMENT_NAME,\n" +
				"    COUNT(e2.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT\n" +
				"FROM EMPLOYEE e1\n" +
				"JOIN DEPARTMENT d \n" +
				"    ON e1.DEPARTMENT = d.DEPARTMENT_ID\n" +
				"LEFT JOIN EMPLOYEE e2 \n" +
				"    ON e1.DEPARTMENT = e2.DEPARTMENT\n" +
				"    AND e2.DOB > e1.DOB\n" +
				"GROUP BY \n" +
				"    e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME\n" +
				"ORDER BY \n" +
				"    e1.EMP_ID DESC;"

		JSONObject submissionBody = new JSONObject();
		submissionBody.put("finalQuery", finalSQLQuery);
		String submissionResponse = webClient.post()
				.uri("https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA")
				.header("Authorization", accessToken)
				.contentType(MediaType.APPLICATION_JSON)
				.body(BodyInserters.fromValue(submissionBody.toString()))
				.retrieve()
				.bodyToMono(String.class)
				.block();

		System.out.println("Submission Response: " + submissionResponse);
	}
}
