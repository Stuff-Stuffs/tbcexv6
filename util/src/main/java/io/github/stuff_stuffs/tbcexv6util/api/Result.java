package io.github.stuff_stuffs.tbcexv6util.api;

import com.mojang.datafixers.util.Unit;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

public sealed interface Result<T, E> {
    record Success<T, E>(T val) implements Result<T, E> {
        public static final Success<Unit, ?> UNIT = success(Unit.INSTANCE);

        public <E0> Success<T, E0> cast() {
            //noinspection unchecked
            return (Success<T, E0>) this;
        }
    }

    record Failure<T, E>(E error) implements Result<T, E> {
        public <T0> Failure<T0, E> cast() {
            //noinspection unchecked
            return (Failure<T0, E>) this;
        }
    }

    static <T, E> Success<T, E> success(final T val) {
        return new Success<>(val);
    }

    static <T, E> Failure<T, E> failure(final E error) {
        return new Failure<>(error);
    }

    default Success<T, E> expectSuccess() {
        return switch (this) {
            case final Success<T, E> success -> success;
            case final Failure<T, E> ignored -> throw new RuntimeException("Expected success, found failure");
        };
    }

    default Failure<T, E> expectFailure() {
        return switch (this) {
            case final Success<T, E> ignored -> throw new RuntimeException("Expected Failure, found Success");
            case final Failure<T, E> failure -> failure;
        };
    }

    default <E0> Success<T, E0> successOrElse(final T val) {
        return switch (this) {
            case final Success<T, E> success -> success.cast();
            default -> success(val);
        };
    }

    default <T0> Failure<T0, E> failureOrElse(final E val) {
        return switch (this) {
            case final Success<T, E> success -> failure(val);
            case final Failure<T, E> failure -> failure.cast();
        };
    }

    default <E0> Success<T, E0> successOrElseGet(final Supplier<? extends T> val) {
        return switch (this) {
            case final Success<T, E> success -> success.cast();
            case final Failure<T, E> failure -> success(val.get());
        };
    }

    default <T0> Failure<T0, E> failureOrElseGet(final Supplier<? extends E> val) {
        return switch (this) {
            case final Success<T, E> success -> failure(val.get());
            case final Failure<T, E> failure -> failure.cast();
        };
    }

    default T extractSuccessOrElse(final T val) {
        return switch (this) {
            case final Success<T, E> success -> success.val;
            case final Failure<T, E> failure -> val;
        };
    }

    default E extractFailureOrElse(final E val) {
        return switch (this) {
            case final Success<T, E> success -> val;
            case final Failure<T, E> failure -> failure.error;
        };
    }

    default <E0> Result<T, E0> castSuccess() {
        return expectSuccess().cast();
    }

    default <T0> Result<T0, E> castFailure() {
        return expectFailure().cast();
    }

    default <T0> Result<T0, E> mapSuccess(final Function<T, T0> function) {
        return switch (this) {
            case final Success<T, E> success -> success(function.apply(success.val));
            case final Failure<T, E> failure -> failure.cast();
        };
    }

    default <E0> Result<T, E0> mapFailure(final Function<E, E0> function) {
        return switch (this) {
            case final Failure<T, E> failure -> failure(function.apply(failure.error));
            case final Success<T, E> success -> success.cast();
        };
    }

    default <T0, E0> Result<T0, E0> map(final Function<T, T0> successMap, final Function<E, E0> failureMap) {
        return mapSuccess(successMap).mapFailure(failureMap);
    }

    default <T0> T0 extract(final Function<T, T0> successMap, final Function<E, T0> failureMap) {
        return switch (this) {
            case final Success<T, E> success -> successMap.apply(success.val);
            case final Failure<T, E> failure -> failureMap.apply(failure.error);
        };
    }

    default <T0, E0> Result<T0, E0> flatmap(final Function<T, Result<T0, E0>> successMap, final Function<E, Result<T0, E0>> failureMap) {
        return switch (this) {
            case final Success<T, E> success -> successMap.apply(success.val);
            case final Failure<T, E> failure -> failureMap.apply(failure.error);
        };
    }

    default <T0> Result<T0, E> flatmapSuccess(final Function<T, Result<T0, E>> function) {
        return switch (this) {
            case final Success<T, E> success -> function.apply(success.val);
            case final Failure<T, E> failure -> failure.cast();
        };
    }

    default <E0> Result<T, E0> flatmapFailure(final Function<E, Result<T, E0>> function) {
        return switch (this) {
            case final Success<T, E> success -> success.cast();
            case final Failure<T, E> failure -> function.apply(failure.error);
        };
    }

    default <T0> Result<T, E> fold(final Result<T0, E> other, final BiFunction<T, T0, T> combiner, final BiFunction<E, E, E> errorCombiner) {
        record Pair<T, T0, E>(Result<T, E> first, Result<T0, E> second) {
        }
        return switch (new Pair<>(this, other)) {
            case Pair(final Success<T, E> first, final Success<T0, E> second) ->
                    success(combiner.apply(first.val, second.val));
            case Pair(final Success<T, E> first, final Failure<T0, E> second) -> failure(second.error);
            case Pair(final Failure<T, E> first, final Success<T0, E> second) -> failure(first.error);
            case Pair(final Failure<T, E> first, final Failure<T0, E> second) ->
                    failure(errorCombiner.apply(first.error, second.error));
        };
    }

    static <T, T0> Accumulator<T, Unit, T0, Unit> anyFailure(final Function<List<T>, T0> converter) {
        return new Accumulator<>((successes, failures) -> {
            if (failures.isEmpty()) {
                return success(converter.apply(successes));
            }
            return failure(Unit.INSTANCE);
        });
    }

    static <T> Accumulator<T, Unit, List<T>, Unit> listAnyFailure() {
        return anyFailure(Function.identity());
    }

    final class Accumulator<T, E, T0, E0> {
        private final List<T> successes;
        private final List<E> failures;
        private final BiFunction<List<T>, List<E>, Result<T0, E0>> factory;

        public Accumulator(final BiFunction<List<T>, List<E>, Result<T0, E0>> factory) {
            this.factory = factory;
            successes = new ArrayList<>();
            failures = new ArrayList<>();
        }

        public void acceptRawSuccess(final T success) {
            successes.add(success);
        }

        public void acceptRawFailure(final E failure) {
            failures.add(failure);
        }

        public void accept(final Result<T, E> result) {
            switch (result) {
                case final Success<T, E> success -> acceptRawSuccess(success.val);
                case final Failure<T, E> failure -> acceptRawFailure(failure.error);
            }
        }

        public void acceptSuccessList(final Result<List<T>, E> result) {
            switch (result) {
                case final Success<List<T>, E> success -> {
                    for (final T item : success.val) {
                        acceptRawSuccess(item);
                    }
                }
                case final Failure<List<T>, E> failure -> acceptRawFailure(failure.error);
            }
        }

        public void acceptFailureList(final Result<T, List<E>> result) {
            switch (result) {
                case final Success<T, List<E>> success -> acceptRawSuccess(success.val);
                case final Failure<T, List<E>> failure -> {
                    for (final E item : failure.error) {
                        acceptRawFailure(item);
                    }
                }
            }
        }

        public void acceptList(final Result<List<T>, List<E>> result) {
            switch (result) {
                case final Success<List<T>, List<E>> success -> {
                    for (final T item : success.val) {
                        acceptRawSuccess(item);
                    }
                }
                case final Failure<List<T>, List<E>> failure -> {
                    for (final E item : failure.error) {
                        acceptRawFailure(item);
                    }
                }
            }
        }

        public void acceptRawSuccessList(final List<T> list) {
            for (final T val : list) {
                acceptRawSuccess(val);
            }
        }

        public void acceptRawFailureList(final List<E> list) {
            for (final E val : list) {
                acceptRawFailure(val);
            }
        }

        public Result<T0, E0> get() {
            return factory.apply(successes, failures);
        }
    }
}