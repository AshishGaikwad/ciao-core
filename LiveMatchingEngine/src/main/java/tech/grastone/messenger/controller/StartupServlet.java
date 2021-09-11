package tech.grastone.messenger.controller;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import tech.grastone.matching.MatchBroadcaster;
import tech.grastone.matching.MatchingEngine;
import tech.grastone.messenger.broadcasters.MessageBroadcaster;
import tech.grastone.messenger.broadcasters.SystemHandler;

public class StartupServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	public void init(ServletConfig config) throws ServletException {
		System.out.println("Starting Match Engine.");
		new Thread(() -> {
			new MatchingEngine().match();
		}).start();	

		System.out.println("Starting Message Broadcaster.");
		new MessageBroadcaster().start();
		
		new SystemHandler().start();

		System.out.println("Starting Match Broadcaster.");
		new Thread(() -> {
			MatchBroadcaster.getInstance().broadcast();
		}).start();
		

	}

}
