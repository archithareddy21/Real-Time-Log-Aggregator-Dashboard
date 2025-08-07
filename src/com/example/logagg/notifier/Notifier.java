package com.example.logagg.notifier;

import java.util.List;

/**  
 * Generic alert channel.  
 */
public interface Notifier {
    void notifyAlert(List<String> ruleNames, String line);
}
