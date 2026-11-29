package snownee.fruits.datagen;

import java.util.Objects;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagBuilder;
import net.minecraft.tags.TagKey;

/**
 * Tag appender that accepts registry values directly.
 *
 * <p>Minecraft 26.2 removed the value based tag appenders from {@code TagsProvider}; the remaining ones only accept
 * {@link net.minecraft.resources.ResourceKey}s. This wrapper keeps the data generators readable by resolving values to
 * ids again.
 */
public final class ValueTagAppender<T> {
	private final TagBuilder builder;
	private final Registry<T> registry;

	private ValueTagAppender(TagBuilder builder, Registry<T> registry) {
		this.builder = builder;
		this.registry = registry;
	}

	public static <T> ValueTagAppender<T> of(TagBuilder builder, Registry<T> registry) {
		return new ValueTagAppender<>(builder, registry);
	}

	@SafeVarargs
	public final ValueTagAppender<T> add(T... values) {
		for (T value : values) {
			builder.addElement(key(value));
		}
		return this;
	}

	public ValueTagAppender<T> addOptional(T value) {
		builder.addOptionalElement(key(value));
		return this;
	}

	public ValueTagAppender<T> addTag(TagKey<T> tag) {
		builder.addTag(tag.location());
		return this;
	}

	public ValueTagAppender<T> addOptionalTag(TagKey<T> tag) {
		builder.addOptionalTag(tag.location());
		return this;
	}

	public ValueTagAppender<T> addElement(Identifier id) {
		builder.addElement(id);
		return this;
	}

	public ValueTagAppender<T> addOptionalElement(Identifier id) {
		builder.addOptionalElement(id);
		return this;
	}

	private Identifier key(T value) {
		return Objects.requireNonNull(registry.getKey(value), () -> "Unregistered tag value: " + value);
	}
}
