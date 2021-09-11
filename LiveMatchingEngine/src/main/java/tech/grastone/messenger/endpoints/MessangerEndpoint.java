package tech.grastone.messenger.endpoints;

import java.io.IOException;
import java.util.Map.Entry;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.google.gson.Gson;

import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import tech.grastone.matching.RequestBody;
import tech.grastone.messenger.config.MessageConfig;
import tech.grastone.messenger.handler.MessageDecoder;
import tech.grastone.messenger.handler.MessageEncoder;
import tech.grastone.messenger.model.MessageBean;

@ServerEndpoint(value = "/messenger/{username}", decoders = MessageDecoder.class, encoders = MessageEncoder.class)
public class MessangerEndpoint {
	private Gson gson = new Gson();
	ExecutorService lExecutors = Executors.newFixedThreadPool(3);
	@OnOpen
	public void onOpen(Session session, @PathParam("username") String username) {
		try {
			MessageConfig.getInstance().getUserSessionData().put(username, session);
			MessageConfig.getInstance().getMessageHandlerQueue().add(new MessageBean("SYSTEM", username, "Session is opened"));
			//System.out.println(" username connected == " + username.toString());
			try {
				onlineUserCountBroadcast();
			} catch (Exception e) {
				e.printStackTrace();
			}
		} catch (Exception e) {
			//System.out.println("Error occured onOpen");
			e.printStackTrace();
		}
	}

	@OnMessage(maxMessageSize = 5242880)
	public void onMessage(Session session, MessageBean message) {
		try {
			if (message.getRecieverAddress().equalsIgnoreCase("SYSTEM")) {
				//System.out.println("SYSTEM message == "+message);
				MessageConfig.getInstance().getSystemHandlerQueue().add(message);
			} else {
				//System.out.println(message.getRecieverAddress());
				MessageConfig.getInstance().getMessageHandlerQueue().add(message);
			}
			//System.out.println("Message recieved == " + message.toString());
		} catch (Exception e) {
			//System.out.println("Error occured onMessage");
			e.printStackTrace();
		}
	}

	@OnClose
	public void onClose(Session session, @PathParam("username") String username) {
		try {
			MessageConfig.getInstance().getUserSessionData().remove(username);
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("Error occured onCLose");
		}
		
		try {
			onlineUserCountBroadcast();
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	@OnError
	public void onError(Session session, Throwable throwable) {
		//throwable.printStackTrace();
		System.out.println(throwable.getMessage());
		try {
			onlineUserCountBroadcast();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void onlineUserCountBroadcast() {
		
		lExecutors.execute(new Runnable() {
			@Override
			public void run() {
				try {
				long size = MessageConfig.getInstance().getUserSessionData().size();
				MessageBean bean = null;
				RequestBody requestBody =null;
				
				
				
				for (Entry<String, Session> entry : MessageConfig.getInstance().getUserSessionData().entrySet()) {
					try {
						requestBody = new RequestBody();
						requestBody.setId(Integer.parseInt(entry.getKey()));
						requestBody.setMsgType("ONLINE_USERS");
						requestBody.setMsgText(""+size);
						requestBody.setServiceId(3);
						requestBody.setServiceType("ONLINE_USERS");
						requestBody.setInitiator(true);
						bean = new MessageBean("SYSTEM", "" + entry.getKey(), requestBody);
						entry.getValue().getBasicRemote()
								.sendText(gson.toJson(bean));
					} catch (IOException e) {
						e.printStackTrace();
					}
				}
				}catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
		
	}

}
