
package com.tempapp.dto;

import jakarta.validation.constraints.Min;

public class PomodoroSessionUpdateRequest {

    @Min(value = 0, message = "Фактическое время работы не может быть отрицательным")
    private Integer actualWorkSeconds;

    @Min(value = 0, message = "Фактическое время перерывов не может быть отрицательным")
    private Integer actualBreakSeconds;

    private Boolean savePartialResult;

    public Integer getActualWorkSeconds() {
        return actualWorkSeconds;
    }

    public void setActualWorkSeconds(Integer actualWorkSeconds) {
        this.actualWorkSeconds = actualWorkSeconds;
    }

    public Integer getActualBreakSeconds() {
        return actualBreakSeconds;
    }

    public void setActualBreakSeconds(Integer actualBreakSeconds) {
        this.actualBreakSeconds = actualBreakSeconds;
    }

    public Boolean getSavePartialResult() {
        return savePartialResult;
    }

    public void setSavePartialResult(Boolean savePartialResult) {
        this.savePartialResult = savePartialResult;
    }
}
