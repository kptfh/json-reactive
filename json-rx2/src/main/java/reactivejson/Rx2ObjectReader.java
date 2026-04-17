package reactivejson;


import io.reactivex.Flowable;
import io.reactivex.Single;
import org.reactivestreams.Publisher;
import tools.jackson.core.json.JsonFactory;
import tools.jackson.databind.ObjectReader;

import java.nio.ByteBuffer;

public class Rx2ObjectReader {

	private final JsonFactory jsonFactory;

	public Rx2ObjectReader(JsonFactory jsonFactory) {
		this.jsonFactory = jsonFactory;
	}

	public <T> Flowable<T> readElements(Publisher<ByteBuffer> input, ObjectReader objectReader) {
		NonBlockingObjectReader nonBlockingObjectReader = new NonBlockingObjectReader(
				jsonFactory, true, objectReader);

		return readImpl(input, nonBlockingObjectReader);
	}

	public <T> Single<T> read(Publisher<ByteBuffer> input, ObjectReader objectReader) {
		NonBlockingObjectReader nonBlockingObjectReader = new NonBlockingObjectReader(
				jsonFactory, false, objectReader);

		return this.<T>readImpl(input, nonBlockingObjectReader).firstOrError();
	}

	private <T> Flowable<T> readImpl(Publisher<ByteBuffer> input, NonBlockingObjectReader reader) {
		return Flowable.fromPublisher(input)
				.concatMap(byteBuffer -> Flowable.fromIterable(reader.<T>readObjects(byteBuffer)))
				.concatWith(Flowable.defer(() -> Flowable.fromIterable(reader.<T>endOfInput())));
	}
}
