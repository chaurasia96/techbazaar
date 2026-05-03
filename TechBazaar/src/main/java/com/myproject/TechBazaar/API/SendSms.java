package com.myproject.TechBazaar.API;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class SendSms {
      
	 public void sendEnquiryMessage(String contactNo)
	 {
		 try {
			// Encode only the message
				String message = URLEncoder.encode("Thanks for enquiry we will contact you soon.\n\n\n-Bulk SMS", "UTF-8");

				// Construct final URL
				String urlString = "http://sms.bulkssms.com/submitsms.jsp?"
						+ "user=BRIJESH"
						+ "&key=066c862acdXX"
						+ "&mobile=" + contactNo
						+ "&message=" + message
						+ "&senderid=UPDSMS"
						+ "&accusage=1"
						+ "&entityid=1201159543060917386"
						+ "&tempid=1207169476099469445";
				
				URL url = new URL(urlString);
				
				//Open connection for Get
				HttpURLConnection conn = (HttpURLConnection) url.openConnection();
				conn.setRequestMethod("GET");
				
				//Read the responses
				BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
				String inputLine;
				
			    StringBuilder content = new StringBuilder();
			    
			    while((inputLine = reader.readLine()) !=null)
			    {
			    	content.append(inputLine);
			    }
			    
			    reader.close();
			    conn.disconnect();
			    
			    //Print response from the server
			    System.err.println("Response = "+content.toString());
			
		} catch (Exception e) {
			System.err.println("Error : " + e.getMessage());
		}
	 }
}
