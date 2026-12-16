
package Mahnoor.Model;

import java.time.LocalDate;

public class ActivityResult {

    private String activityId;
    private LocalDate completionDate;
    private String summary;

    public ActivityResult(String activityId, LocalDate completionDate,
                          String summary) {
        this.activityId = activityId;
        this.completionDate = completionDate;
        this.summary = summary;
    }

    public String getActivityId() {
        return activityId;
    }

    public LocalDate getCompletionDate() {
        return completionDate;
    }

    public String getSummary() {
        return summary;
    }

    public void setActivityId(String activityId) {
        this.activityId = activityId;
    }

    public void setCompletionDate(LocalDate completionDate) {
        this.completionDate = completionDate;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }
}
