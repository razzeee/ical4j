package net.fortuna.ical4j.transform.recurrence;

import net.fortuna.ical4j.model.TemporalComparator;
import net.fortuna.ical4j.transform.Transformer;

import java.time.temporal.Temporal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Applies BYSETPOS rules to <code>dates</code>. Valid positions are from 1 to the size of the date list. Invalid
 * positions are ignored.
 */
public class BySetPosRule<T extends Temporal> implements Transformer<List<T>> {

    private static final Comparator<Temporal> ONSET_COMPARATOR = TemporalComparator.INSTANCE;

    private final List<Integer> setPosList;

    public BySetPosRule(List<Integer> setPosList) {
        this.setPosList = setPosList;
    }

    @Override
    public List<T> apply(List<T> dates) {
        // return if no SETPOS rules specified..
        if (setPosList.isEmpty() || dates.isEmpty()) {
            return dates;
        }
        // sort the list before processing..
        dates.sort(ONSET_COMPARATOR);

        List<T> uniqueDates = dates.stream().distinct().collect(Collectors.toList());

        final List<T> setPosDates = new ArrayList<>();
        final int size = uniqueDates.size();
        for (final int setPos : setPosList) {
            if (setPos > 0 && setPos <= size) {
                setPosDates.add(uniqueDates.get(setPos - 1));
            } else if (setPos < 0 && setPos >= -size) {
                setPosDates.add(uniqueDates.get(size + setPos));
            }
        }
        return setPosDates.stream().distinct().collect(Collectors.toList());
    }
}
