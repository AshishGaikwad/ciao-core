package tech.grastone.matching;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import com.google.gson.Gson;

import tech.grastone.messenger.config.MessageConfig;
import tech.grastone.messenger.model.MessageBean;

public class MatchBroadcaster {

	private BlockingQueue<int[]> broadcastQueue = null;
	private static MatchBroadcaster lMatchBroadcaster = null;

	private MatchBroadcaster() {
		broadcastQueue = new LinkedBlockingQueue<int[]>();

	}

	public static MatchBroadcaster getInstance() {
		if (lMatchBroadcaster == null) {
			synchronized (MatchBroadcaster.class) {
				lMatchBroadcaster = new MatchBroadcaster();
			}
		}
		return lMatchBroadcaster;

	}

	public void broadcast() {
		System.out.println("MATCH BROADCASTER STARTED");
		while (true) {
			try {
				int[] data = MessageConfig.getInstance().getMatchBroadcastQueue().take();
//				System.out.println(data[0] + "---Matched with---" + data[1]);
				RequestBody requestBody = new RequestBody();
				MessageBean bean = null;

				try {
					if (MessageConfig.getInstance().getUserSessionData().get(data[0] + "") != null
							&& MessageConfig.getInstance().getUserSessionData().get(data[1] + "") != null) {
						requestBody.setId(data[0]);
						requestBody.setMsgType("STRANGER_MATCHED");
						requestBody.setMsgText("STRANGER_MATCHED");
						requestBody.setServiceId(2);
						requestBody.setServiceType("STRANGER_MATCHED");
						requestBody.setMatchedWith(data[1]);
						requestBody.setInitiator(true);
						bean = new MessageBean("SYSTEM", "" + data[0], requestBody);

						MessageConfig.getInstance().getUserSessionData().get(data[0] + "").getBasicRemote()
								.sendText(new Gson().toJson(bean));

						requestBody = new RequestBody();
						requestBody.setId(data[1]);
						requestBody.setMsgType("STRANGER_MATCHED");
						requestBody.setMsgText("STRANGER_MATCHED");
						requestBody.setServiceId(2);
						requestBody.setServiceType("STRANGER_MATCHED");
						requestBody.setMatchedWith(data[0]);
						requestBody.setInitiator(false);
						bean = new MessageBean("SYSTEM", "" + data[1], requestBody);
						MessageConfig.getInstance().getUserSessionData().get(data[1] + "").getBasicRemote()
								.sendText(new Gson().toJson(bean));
					} else {

						if (MessageConfig.getInstance().getUserSessionData().get(data[0] + "") != null) {
							MessageConfig.getInstance().getMatchingQueue().put(data[0]);
						}

						if (MessageConfig.getInstance().getUserSessionData().get(data[1] + "") != null) {
							MessageConfig.getInstance().getMatchingQueue().put(data[1]);
						}
					}
				} catch (Exception e) {
					e.printStackTrace();
				}

				Thread.sleep(100);

			} catch (Exception e) {
				e.printStackTrace();
			}
		}

	}

	public BlockingQueue<int[]> getBroadcastQueue() {
		return broadcastQueue;
	}

}
