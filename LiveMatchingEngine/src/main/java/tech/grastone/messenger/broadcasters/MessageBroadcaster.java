package tech.grastone.messenger.broadcasters;

import java.io.IOException;

import com.google.gson.Gson;

import tech.grastone.messenger.config.MessageConfig;
import tech.grastone.messenger.model.MessageBean;

public class MessageBroadcaster extends Thread {

	private Gson gson = new Gson();

	@Override
	public void run() {

		MessageBean holdBean = null;

		while (true) {

			if (!MessageConfig.getInstance().getMessageHandlerQueue().isEmpty()) {

				try {
					holdBean = MessageConfig.getInstance().getMessageHandlerQueue().take();
					MessageConfig.getInstance().getUserSessionData().get(holdBean.getRecieverAddress()).getBasicRemote()
							.sendText(gson.toJson(holdBean));
				} catch (InterruptedException e) {
					e.printStackTrace();
				} catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				} catch (Exception e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}

			}

		}
	}

}
