package reactivejson;


import org.reactivestreams.Publisher;
import reactor.core.publisher.Flux;
import tools.jackson.core.json.JsonFactory;
import tools.jackson.databind.ObjectReader;
import reactor.core.publisher.Mono;

import java.nio.ByteBuffer;

public class ReactorObjectReader {

	private final JsonFactory jsonFactory;

	public ReactorObjectReader(JsonFactory jsonFactory) {
		this.jsonFactory = jsonFactory;
	}

	public <T> Flux<T> readElements(Publisher<ByteBuffer> input, ObjectReader objectReader) {
		NonBlockingObjectReader nonBlockingObjectReader = new NonBlockingObjectReader(
				jsonFactory, true, objectReader);

		return readImpl(input, nonBlockingObjectReader);
	}

	public <T> Mono<T> read(Publisher<ByteBuffer> input, ObjectReader objectReader) {
		NonBlockingObjectReader nonBlockingObjectReader = new NonBlockingObjectReader(
				jsonFactory, false, objectReader);

		return this.<T>readImpl(input, nonBlockingObjectReader).singleOrEmpty();
	}

	private <T> Flux<T> readImpl(Publisher<ByteBuffer> input, NonBlockingObjectReader reader) {
		return Flux.concat(
				Flux.from(input).concatMap(
						byteBuffer -> Flux.fromIterable(reader.<T>readObjects(byteBuffer))),
				Flux.defer(() -> Flux.fromIterable(reader.<T>endOfInput())));
	}
}
