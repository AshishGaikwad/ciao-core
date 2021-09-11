package tech.grastone.messenger.config;

import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;

import com.google.gson.Gson;

import jakarta.websocket.Session;
import tech.grastone.matching.RequestBody;
import tech.grastone.messenger.model.MessageBean;

public class MessageConfig {

	private Gson gson = new Gson();
	private BlockingQueue<MessageBean> messageHandlerQueue = null;
	private BlockingQueue<MessageBean> systemHandlerQueue = null;
	
	private BlockingQueue<int[]> matchBroadcastQueue = null;
	private static MessageConfig lMessageConfig = null;
	private Map<String, Session> userSessionData = null;
	private Map<Integer, RequestBody> usersMap = null;
	private Map<String, List<Integer>> matchMap = null;
	private BlockingQueue<Integer> matchingQueue = null;

	private MessageConfig() {
		messageHandlerQueue = new LinkedBlockingQueue<>();
		systemHandlerQueue = new LinkedBlockingQueue<>();
		matchBroadcastQueue = new LinkedBlockingQueue<int[]>();
		userSessionData = new ConcurrentHashMap<>();
		usersMap = new ConcurrentHashMap<>();
		matchMap = new ConcurrentHashMap<>();
		matchingQueue = new LinkedBlockingQueue<Integer>(100);
	}

	public static MessageConfig getInstance() {
		if (lMessageConfig == null) {
			synchronized (MessageConfig.class) {
				if (lMessageConfig == null) {
					lMessageConfig = new MessageConfig();
				}
			}
		}
		return lMessageConfig;
	}
	
	

	public BlockingQueue<int[]> getMatchBroadcastQueue() {
		return matchBroadcastQueue;
	}

	public void setMatchBroadcastQueue(BlockingQueue<int[]> matchBroadcastQueue) {
		this.matchBroadcastQueue = matchBroadcastQueue;
	}

	public void setMessageHandlerQueue(BlockingQueue<MessageBean> messageHandlerQueue) {
		this.messageHandlerQueue = messageHandlerQueue;
	}

	public void setSystemHandlerQueue(BlockingQueue<MessageBean> systemHandlerQueue) {
		this.systemHandlerQueue = systemHandlerQueue;
	}

	public synchronized BlockingQueue<MessageBean> getMessageHandlerQueue() {
		return messageHandlerQueue;
	}

	public Map<String, Session> getUserSessionData() {
		return userSessionData;
	}

	public BlockingQueue<MessageBean> getSystemHandlerQueue() {
		return systemHandlerQueue;
	}
	

	public Map<Integer, RequestBody> getUsersMap() {
		return usersMap;
	}

	public void setUsersMap(Map<Integer, RequestBody> usersMap) {
		this.usersMap = usersMap;
	}

	public Map<String, List<Integer>> getMatchMap() {
		return matchMap;
	}

	public void setMatchMap(Map<String, List<Integer>> matchMap) {
		this.matchMap = matchMap;
	}

	public synchronized BlockingQueue<Integer> getMatchingQueue() {
		return matchingQueue;
	}

	public void setMatchingQueue(BlockingQueue<Integer> matchingQueue) {
		this.matchingQueue = matchingQueue;
	}

	public String getJsonUserData() {
		return gson.toJson(userSessionData.keySet());
	}
	
	

}
