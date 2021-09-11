package tech.grastone.messenger.broadcasters;

import java.io.IOException;
import java.util.LinkedList;
import java.util.Map.Entry;

import com.google.gson.Gson;

import jakarta.websocket.Session;
import tech.grastone.matching.RequestBody;
import tech.grastone.messenger.config.MessageConfig;
import tech.grastone.messenger.model.MessageBean;

public class SystemHandler extends Thread {
	

	@Override
	public void run() {
		System.out.println("SYSTEM HANDLER STARTED");

		MessageBean holdBean = null;

		while (true) {

			if (!MessageConfig.getInstance().getSystemHandlerQueue().isEmpty()) {

				try {
					holdBean = MessageConfig.getInstance().getSystemHandlerQueue().take();

//					System.out.println("holdBean==" + holdBean);
//					System.out.println("INSIDE SYSTEM HANDLER");

					// RequestBody lMatchingUserEntity =
					// gson.fromJson(holdBean.getMessageBody(),RequestBody.class);
					RequestBody lMatchingUserEntity = holdBean.getMessageBody();
					if (lMatchingUserEntity.getMsgType().equalsIgnoreCase("START_MATCHING")) {
						if (!MessageConfig.getInstance().getMatchingQueue().contains(lMatchingUserEntity.getId())) {
							MessageConfig.getInstance().getUsersMap().put(lMatchingUserEntity.getId(),
									lMatchingUserEntity);
							try {
								MessageConfig.getInstance().getUsersMap().put(lMatchingUserEntity.getId(),
										lMatchingUserEntity);
								if (MessageConfig.getInstance().getMatchMap()
										.containsKey("GENDER_" + lMatchingUserEntity.getGender())) {
									MessageConfig.getInstance().getMatchMap()
											.get("GENDER_" + lMatchingUserEntity.getGender())
											.add(lMatchingUserEntity.getId());
								} else {
									MessageConfig.getInstance().getMatchMap().put(
											"GENDER_" + lMatchingUserEntity.getGender(), new LinkedList<Integer>());
									MessageConfig.getInstance().getMatchMap()
											.get("GENDER_" + lMatchingUserEntity.getGender())
											.add(lMatchingUserEntity.getId());
								}

								if (MessageConfig.getInstance().getMatchingQueue().size() > 1000) {
									Thread.sleep(5000);
								} else {
									Thread.sleep(100);
								}
								MessageConfig.getInstance().getMatchingQueue().put(lMatchingUserEntity.getId());
								

//							System.out.println(MessageConfig.getInstance().getMatchingQueue().toString());
							} catch (Exception e) {
								e.printStackTrace();
							}
						} else {

							System.out.println("Already exists");
						}

					}

					holdBean = null;
				} catch (InterruptedException e) {
					e.printStackTrace();
				} catch (Exception e) {
					e.printStackTrace();
				}

			}

		}
	}


}
