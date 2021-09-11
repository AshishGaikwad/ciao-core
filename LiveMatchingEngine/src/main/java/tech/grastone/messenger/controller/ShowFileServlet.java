package tech.grastone.messenger.controller;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Random;
import java.util.ResourceBundle;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Servlet implementation class ShowFileServlet
 */
@WebServlet("/ShowFileServlet")
public class ShowFileServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		ResourceBundle rd = ResourceBundle.getBundle("config");
		String fileLocation = rd.getString("file.storage.location");
		File[] files = new File(fileLocation).listFiles();
		Random rand = new Random();
		File file = files[rand.nextInt(files.length)];
	
		InputStream input = new FileInputStream(file);
		
		response.setContentType("video/mp4");
		response.setHeader("Content-Disposition", "inline; filename=\""+ file + "\"");
		OutputStream output = response.getOutputStream();
		byte[] buffer = new byte[2096];
		int read = 0;
		while ((read = input.read(buffer)) != -1) {
			output.write(buffer, 0, read);
		}
		input.close();
		output.flush();
		output.close();
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse
	 *      response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		doGet(request, response);
	}

}
