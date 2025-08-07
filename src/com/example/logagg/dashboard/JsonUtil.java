package com.example.logagg.dashboard;

import com.example.logagg.StatsCollector.Alert;

import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

/**  
 * Minimal JSON helpers for Map<String,Long> and Alert lists.  
 */
public class JsonUtil {
    public static String mapToJson(Map<String,Long> map) {
        StringJoiner sj = new StringJoiner(",", "{", "}");
        map.forEach((k,v) ->
            sj.add("\"" + k + "\":" + v)
        );
        return sj.toString();
    }

    public static String alertsToJson(List<Alert> alerts) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < alerts.size(); i++) {
            Alert a = alerts.get(i);
            sb.append("{")
              .append("\"timestamp\":\"").append(a.timestamp).append("\",")
              .append("\"rules\":").append(listToJson(a.rules)).append(",")
              .append("\"line\":\"").append(a.line.replace("\"", "\\\"")).append("\"")
              .append("}");
            if (i < alerts.size()-1) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }

    private static String listToJson(List<String> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            sb.append("\"").append(list.get(i)).append("\"");
            if (i < list.size()-1) sb.append(",");
        }
        return sb.append("]").toString();
    }
}
