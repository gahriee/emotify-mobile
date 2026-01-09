package com.example.Moodtracker.Utils;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;


public class CalendarUtils {
    public static Date getDateFromString(String str, String str2) {
        String[] split = str.split(str2);
        int parseInt = Integer.parseInt(split[2]);
        int parseInt2 = Integer.parseInt(split[1]);
        int parseInt3 = Integer.parseInt(split[0]);
        Date date = new Date();
        date.setDate(parseInt);
        date.setMonth(parseInt2 - 1);
        date.setYear(parseInt3 - 1900);
        return date;
    }

    public static ArrayList<Date> getDatesInRange(Date date, Date date2) {
        ArrayList<Date> arrayList = new ArrayList<>();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        while (calendar.getTime().before(date2)) {
            arrayList.add(calendar.getTime());
            calendar.add(5, 1);
        }
        arrayList.add(date2);
        return arrayList;
    }
}
