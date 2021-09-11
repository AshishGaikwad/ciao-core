package tech.grastone.matching;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

import tech.grastone.messenger.config.MessageConfig;

public class MatchingEngine {

	private static String[] lKeywords = { "BTS", "ONE DIRECRTION", "TIKTOK", "SNAPCHAT", "GIRLS", "BOYS", "AYUSH", "JB",
			"INDIA", "USA" };

	public void match() {
		RequestBody lEntity = null;
		while (true) {
			try {
				if (MessageConfig.getInstance().getMatchingQueue().size() >= 2) {
					int id = 0;
					synchronized (MatchingEngine.class) {
						id = MessageConfig.getInstance().getMatchingQueue().take();
					}

					lEntity = MessageConfig.getInstance().getUsersMap().get(id);
					if (lEntity != null) {
						if (lEntity.isMatchingPresense()) {
							int fId = find(lEntity);
							if (fId != 0) {
								synchronized (MatchingEngine.class) {
									lEntity.setMatchingPresense(false);
									// System.out.println(matchingQueue.size() + " : Matched with == " + fId);
									// MatchBroadcaster.getInstance().getBroadcastQueue().put(new int[] {
									// lEntity.getId(), fId });

									MessageConfig.getInstance().getMatchBroadcastQueue()
											.put(new int[] { lEntity.getId(), fId });
									try {
										Thread.sleep(100);
									} catch (Exception e) {
										// TODO Auto-generated catch block
										e.printStackTrace();
									}
									lEntity = null;
									MessageConfig.getInstance().getMatchingQueue().remove(fId);
								}
							}else {
								MessageConfig.getInstance().getMatchingQueue().put(id);
							}
						}
					}
				}
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	}

	private int find(RequestBody pCurrentUserInQueue) {
		List<Integer> toFind = null;
		switch (pCurrentUserInQueue.getIntrestedGender()) {
		case 0:
			toFind = MessageConfig.getInstance().getMatchMap().get("GENDER_0");
			break;
		case 1:
			toFind = MessageConfig.getInstance().getMatchMap().get("GENDER_1");
			break;
		default:
			toFind = MessageConfig.getInstance().getMatchMap().get("GENDER_2");
			break;
		}

		if (toFind != null) {
			String keyword = "";
			RequestBody lAnotherUserFromQueue = null;
			int returnId = 0;
			for (int i = 0; i < toFind.size(); i++) {
				Integer key = toFind.get(i);
				if (key != null) {
					lAnotherUserFromQueue = MessageConfig.getInstance().getUsersMap().get(key);

					if (lAnotherUserFromQueue != null) {
						if (pCurrentUserInQueue.getId() != lAnotherUserFromQueue.getId()) {

							if (lAnotherUserFromQueue.isMatchingPresense()) {
								if (lAnotherUserFromQueue.getIntrestedGender() == pCurrentUserInQueue.getGender()) {
									if (pCurrentUserInQueue.getKeywords().length == 0
											&& lAnotherUserFromQueue.getKeywords().length == 0) {
//										System.out.println("Direct match");
										lAnotherUserFromQueue.setMatchingPresense(false);
										returnId = lAnotherUserFromQueue.getId();
										toFind.remove(i);
										MessageConfig.getInstance().getUsersMap().remove(key);
										lAnotherUserFromQueue = null;
										return returnId;
									} else {
										// System.out.println(Arrays.toString(lAnotherUserFromQueue.getKeywords()));
										keyword = matchAnyOneElements(Arrays.asList(pCurrentUserInQueue.getKeywords()),
												Arrays.asList(lAnotherUserFromQueue.getKeywords()));

										if (!keyword.equalsIgnoreCase("")) {
											lAnotherUserFromQueue.setMatchingPresense(false);
											returnId = lAnotherUserFromQueue.getId();
											toFind.remove(i);
											MessageConfig.getInstance().getUsersMap().remove(key);
											lAnotherUserFromQueue = null;
											return returnId;
										}
									}
								}
							}
						}
					}
				}
			}
		}

		return 0;
	}

	private void put(RequestBody pMatchingUserEntity) {
		try {

			MessageConfig.getInstance().getUsersMap().put(pMatchingUserEntity.getId(), pMatchingUserEntity);
			if (MessageConfig.getInstance().getMatchMap().containsKey("GENDER_" + pMatchingUserEntity.getGender())) {
				MessageConfig.getInstance().getMatchMap().get("GENDER_" + pMatchingUserEntity.getGender())
						.add(pMatchingUserEntity.getId());
			} else {
				MessageConfig.getInstance().getMatchMap().put("GENDER_" + pMatchingUserEntity.getGender(),
						new LinkedList<Integer>());
				MessageConfig.getInstance().getMatchMap().get("GENDER_" + pMatchingUserEntity.getGender())
						.add(pMatchingUserEntity.getId());
			}

			if (MessageConfig.getInstance().getMatchingQueue().size() > 1000) {
				Thread.sleep(5000);
			} else {
				Thread.sleep(100);
			}
			MessageConfig.getInstance().getMatchingQueue().put(pMatchingUserEntity.getId());

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	private String matchAnyOneElements(List<String> list1, List<String> list2) {
		for (int i = 0; i < list1.size(); i++) {
			if (list2.contains(list1.get(i))) {
				//System.out.println("Matched with " + list1.get(i));

				return list1.get(i);
			}
		}
		return "";
	}

	public static void main(String[] args) {
		MatchingEngine lEngine = new MatchingEngine();

//		new Thread(() -> {
//			int i = 0;
//			while (i < 10000) {
//				RequestBody user1 = new RequestBody();
//				user1.setId(i);
//				user1.setMatchingPresense(true);
//				user1.setGender((byte) 0);
//				user1.setIntrestedGender((byte) 1);
//				user1.setKeywords(new String[] { lKeywords[new Random().nextInt(lKeywords.length)],
//						lKeywords[new Random().nextInt(lKeywords.length)],
//						lKeywords[new Random().nextInt(lKeywords.length)] });
//				lEngine.put(user1);
//				i++;
//				try {
//					// Thread.sleep(5000);
//				} catch (Exception e) {
//					// TODO Auto-generated catch block
//					e.printStackTrace();
//				}
//			}
//
//		}).start();
//
//		new Thread(() -> {
//			int i = 10000;
//			while (i < 20000) {
//				RequestBody user2 = new RequestBody();
//				user2.setId(i);
//				user2.setMatchingPresense(true);
//				user2.setGender((byte) 1);
//				user2.setIntrestedGender((byte) 0);
//				user2.setKeywords(new String[] { lKeywords[new Random().nextInt(lKeywords.length)],
//						lKeywords[new Random().nextInt(lKeywords.length)],
//						lKeywords[new Random().nextInt(lKeywords.length)] });
//				lEngine.put(user2);
//				i++;
//				try {
//					// Thread.sleep(5000);
//				} catch (Exception e) {
//					// TODO Auto-generated catch block
//					e.printStackTrace();
//				}
//			}
//
//		}).start();

		new Thread(() -> {
			int i = 20000;
			while (i < 30000) {
				RequestBody user2 = new RequestBody();
				user2.setId(i);
				user2.setMatchingPresense(true);
				user2.setGender((byte) 2);
				user2.setIntrestedGender((byte) 2);
				user2.setKeywords(new String[] { lKeywords[new Random().nextInt(lKeywords.length)],
						lKeywords[new Random().nextInt(lKeywords.length)],
						lKeywords[new Random().nextInt(lKeywords.length)] });
				lEngine.put(user2);
				i++;
				try {
					// Thread.sleep(5000);
				} catch (Exception e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}

		}).start();

		new Thread(() -> {
			lEngine.match();
		}).start();

		MatchBroadcaster.getInstance().broadcast();

//		new Thread(() -> {
//			lEngine.match();
//		}).start();

	}

}
