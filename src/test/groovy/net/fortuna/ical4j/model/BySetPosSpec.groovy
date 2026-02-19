package net.fortuna.ical4j.model

import net.fortuna.ical4j.transform.recurrence.Frequency
import spock.lang.Specification
import spock.lang.Unroll
import java.time.temporal.ChronoField

class BySetPosSpec extends Specification {

    @Unroll
    def 'verify multiple BYSETPOS values: #rule'() {
        setup: 'parse recurrence rule'
        def recur = new Recur(rule)
        def startDate = TemporalAdapter.parse(start).temporal
        def endDate = TemporalAdapter.parse(end).temporal
        def expectedDates = []
        expected.each {
            expectedDates << TemporalAdapter.parse(it).temporal
        }

        expect:
        recur.getDates(startDate, endDate) == expectedDates

        where:
        rule                                              | start      | end        || expected
        'FREQ=MONTHLY;BYDAY=MO,TU,WE,TH,FR;BYSETPOS=1'    | '20230101' | '20230228' || ['20230102', '20230201']
        'FREQ=MONTHLY;BYDAY=MO,TU,WE,TH,FR;BYSETPOS=-1'   | '20230101' | '20230228' || ['20230131', '20230228']
        'FREQ=MONTHLY;BYDAY=MO,TU,WE,TH,FR;BYSETPOS=1,-1' | '20230101' | '20230228' || ['20230102', '20230131', '20230201', '20230228']
        'FREQ=MONTHLY;BYDAY=MO,TU,WE,TH,FR;BYSETPOS=1,2'  | '20230101' | '20230201' || ['20230102', '20230103', '20230201']
        'FREQ=WEEKLY;BYDAY=MO,TU,WE,TH,FR,SA,SU;BYSETPOS=1,2' | '20230101' | '20230110' || ['20230101', '20230102', '20230108', '20230109']
    }

    def 'test setPosList parsing'() {
        when:
        def recur = new Recur("FREQ=MONTHLY;BYDAY=MO,TU,WE,TH,FR;BYSETPOS=1,2")

        then:
        recur.getSetPosList() == [1, 2]
    }

    def 'test builder with multiple setPos values'() {
        when:
        def recur = new Recur.Builder().frequency(Frequency.MONTHLY)
                .setPosList(1, 2).build()

        then:
        recur.getSetPosList() == [1, 2]
        recur.toString().contains("BYSETPOS=1,2")
    }

    def 'test setPos with many candidates'() {
        when:
        def recur = new Recur("FREQ=YEARLY;BYMONTHDAY=1,2,3,4,5;BYSETPOS=1,2,3,4,5")
        def start = TemporalAdapter.parse("20230101").temporal
        def end = TemporalAdapter.parse("20231231").temporal
        def dates = recur.getDates(start, end)

        then:
        dates.size() == 5
        dates.collect { it.get(ChronoField.DAY_OF_MONTH) } == [1, 2, 3, 4, 5]
        dates.collect { it.get(ChronoField.MONTH_OF_YEAR) } == [1, 1, 1, 1, 1]
    }

    def 'test duplicates in candidates'() {
        when:
        // BYHOUR=1,1 should produce Jan 1 01:00 twice
        // But BySetPosRule should make them unique, so only one date is returned
        // and BYSETPOS=2 should pick nothing.
        def recur = new Recur("FREQ=DAILY;BYHOUR=1,1;BYSETPOS=1,2")
        def start = TemporalAdapter.parse("20230101T000000").temporal
        def end = TemporalAdapter.parse("20230101T235959").temporal
        def dates = recur.getDates(start, end)

        then:
        dates.size() == 1
        dates[0].get(ChronoField.HOUR_OF_DAY) == 1
    }

    def 'test setPosList toString'() {
        when:
        def recur = new Recur("FREQ=MONTHLY;BYDAY=MO;BYSETPOS=1,2,3")

        then:
        recur.toString().contains("BYSETPOS=1,2,3")
    }
}
