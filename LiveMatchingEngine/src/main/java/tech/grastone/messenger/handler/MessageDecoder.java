package tech.grastone.messenger.handler;

import com.google.gson.Gson;

import jakarta.websocket.DecodeException;
import jakarta.websocket.Decoder;
import tech.grastone.messenger.model.MessageBean;

public class MessageDecoder implements Decoder.Text<MessageBean> {
	private static Gson gson = new Gson();

	@Override
	public MessageBean decode(String message) throws DecodeException {
		// TODO Auto-generated method stub
		return gson.fromJson(message, MessageBean.class);
	}

	@Override
	public boolean willDecode(String message) {
		return (message != null);
	}

}
