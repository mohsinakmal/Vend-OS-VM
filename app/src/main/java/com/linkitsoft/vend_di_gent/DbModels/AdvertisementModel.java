package com.linkitsoft.vend_di_gent.DbModels;

public class AdvertisementModel {

    String id,name,fileUrl,fileType,timeFrom,timeTo,dateFrom,dateTo;
    int autoId;



    public AdvertisementModel() {
    }

    public AdvertisementModel(String id, String name, String fileUrl, String fileType, String timeFrom, String timeTo, String dateFrom, String dateTo) {
        this.id = id;
        this.name = name;
        this.fileUrl = fileUrl;
        this.fileType = fileType;
        this.timeFrom = timeFrom;
        this.timeTo = timeTo;
        this.dateFrom = dateFrom;
        this.dateTo = dateTo;
    }

    public int getAutoId() {
        return autoId;
    }

    public void setAutoId(int autoId) {
        this.autoId = autoId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getFileUrl() {
        return fileUrl;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public String getTimeFrom() {
        return timeFrom;
    }

    public void setTimeFrom(String timeFrom) {
        this.timeFrom = timeFrom;
    }

    public String getTimeTo() {
        return timeTo;
    }

    public void setTimeTo(String timeTo) {
        this.timeTo = timeTo;
    }

    public String getDateFrom() {
        return dateFrom;
    }

    public void setDateFrom(String dateFrom) {
        this.dateFrom = dateFrom;
    }

    public String getDateTo() {
        return dateTo;
    }

    public void setDateTo(String dateTo) {
        this.dateTo = dateTo;
    }
}
