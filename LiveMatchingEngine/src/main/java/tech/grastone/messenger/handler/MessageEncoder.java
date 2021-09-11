package tech.grastone.messenger.handler;

import com.google.gson.Gson;

import jakarta.websocket.EncodeException;
import jakarta.websocket.Encoder;
import tech.grastone.messenger.model.MessageBean;

public class MessageEncoder implements Encoder.Text<MessageBean> {
	private static Gson gson = new Gson();

	@Override
	public String encode(MessageBean message) throws EncodeException {
		 return gson.toJson(message);
	}

}
