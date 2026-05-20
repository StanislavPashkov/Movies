package ru.netology.movies.util;

import androidx.annotation.MainThread;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Специальная LiveData, которая доставляет значение Observer-у ровно ОДИН раз.
 *
 * ЗАЧЕМ НУЖЕН ЭТОТ КЛАСС?
 *
 * Обычный MutableLiveData «запоминает» последнее значение и отдаёт его каждому
 * новому подписчику. Это хорошо для UI-состояния (список фильмов, флаг загрузки),
 * но плохо для одноразовых событий (показ Toast, ошибки).
 *
 * Проблема без SingleLiveEvent:
 *   1. Пользователь видит ошибку → Toast показывается.
 *   2. Пользователь поворачивает экран → Activity пересоздаётся.
 *   3. Activity подписывается на errorMessage снова.
 *   4. LiveData тут же присылает старое значение ошибки → Toast показывается СНОВА.
 *
 * Решение: SingleLiveEvent сбрасывает флаг после первой доставки.
 * Повторная подписка не вызывает Observer, если нового значения не было.
 *
 * @param <T> тип данных (обычно String для текста ошибки)
 */
public class SingleLiveEvent<T> extends MutableLiveData<T> {

    /**
     * Атомарный флаг: true = есть необработанное значение, false = уже доставлено.
     * AtomicBoolean потокобезопасен — его можно безопасно менять из разных потоков.
     */
    private final AtomicBoolean pending = new AtomicBoolean(false);

    /**
     * Подписывает Observer, но с условием: вызывать его только если pending == true.
     *
     * compareAndSet(true, false) — атомарная операция:
     *   «Если сейчас true — поставь false и верни true (выполни Observer)».
     *   «Если сейчас false — ничего не делай и верни false (пропусти)».
     * Это гарантирует, что даже при нескольких подписчиках значение доставится только раз.
     *
     * @param owner    жизненный цикл Activity/Fragment (Observer автоматически
     *                 отписывается, когда Activity уничтожается)
     * @param observer функция-обработчик, которую нужно вызвать с новым значением
     */
    @MainThread
    @Override
    public void observe(@NonNull LifecycleOwner owner, @NonNull Observer<? super T> observer) {
        super.observe(owner, t -> {
            if (pending.compareAndSet(true, false)) {
                observer.onChanged(t);
            }
        });
    }

    /**
     * Устанавливает новое значение с главного потока (UI thread).
     * Помечает pending = true, чтобы Observer получил это значение ровно один раз.
     *
     * @param t новое значение
     */
    @MainThread
    @Override
    public void setValue(@Nullable T t) {
        pending.set(true);
        super.setValue(t);
    }

    /**
     * Устанавливает новое значение из фонового потока.
     * Работает как setValue, но может вызываться не только с главного потока.
     *
     * @param t новое значение
     */
    @Override
    public void postValue(@Nullable T t) {
        pending.set(true);
        super.postValue(t);
    }
}
