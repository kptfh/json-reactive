package reactivejson;

import tools.jackson.core.json.JsonFactory;
import tools.jackson.databind.ObjectReader;
import tools.jackson.databind.util.TokenBuffer;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NonBlockingObjectReader {

	private final Tokenizer tokenizer;
	private final ObjectReader reader;

	public NonBlockingObjectReader(
			JsonFactory jsonFactory, boolean tokenizeArrayElements,
			ObjectReader reader) {

		this.tokenizer = new Tokenizer(jsonFactory, tokenizeArrayElements);
		this.reader = reader;
	}

	public <T> List<T> readObjects(ByteBuffer byteBuffer) {
		List<TokenBuffer> tokenBuffers = tokenizer.tokenize(byteBuffer);
		List<T> objects = new ArrayList<>(tokenBuffers.size());
		for(TokenBuffer tokenBuffer : tokenBuffers){
			objects.add(reader.readValue(tokenBuffer.asParser()));
		}
		return objects;
	}

	public <T> List<T> endOfInput() {
		List<TokenBuffer> tokenBuffers = tokenizer.endOfInput();
		if(tokenBuffers.isEmpty()){
			return Collections.emptyList();
		}
		List<T> objects = new ArrayList<>(tokenBuffers.size());
		for(TokenBuffer tokenBuffer : tokenBuffers){
			objects.add(reader.readValue(tokenBuffer.asParser()));
		}
		return objects;
	}

}
