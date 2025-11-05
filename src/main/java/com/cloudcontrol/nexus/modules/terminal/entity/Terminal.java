package com.cloudcontrol.nexus.modules.terminal.entity;

import com.cloudcontrol.nexus.modules.terminal.enums.TerminalStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 终端实体类
 * 存储播控终端的详细信息
 *
 * @author CloudControl
 */
@Entity
@Table(name = "terminals")
public class Terminal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty("serialNo")
    @Column(name = "serial_no")
    private Integer serialNo;

    /**
     * 设备名称（唯一）
     */
    @Column(name = "device_name", nullable = false, unique = true, length = 255)
    @JsonProperty("deviceName")
    private String deviceName;

    /**
     * 终端账号密码（加密存储）
     */
    @Column(nullable = false)
    @JsonIgnore  // 不在API响应中返回密码
    private String password;

    /**
     * 终端账号名称
     */
    @Column(name = "account_name")
    @JsonProperty("accountName")
    private String accountName;

    /**
     * 所属终端组
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "terminal_group_id")
    @JsonIgnore  // 避免循环引用
    private TerminalGroup terminalGroup;

    /**
     * 设备描述
     */
    @Column(name = "led_description")
    private String ledDescription;

    /**
     * 最后心跳时间
     */
    @Column(name = "last_heartbeat")
    private LocalDateTime lastHeartbeat;

    /**
     * 终端状态
     */
    @Enumerated(EnumType.STRING)
    @Column(length = 64)
    private TerminalStatus status = TerminalStatus.OFFLINE;

    /**
     * 电源状态（0=睡眠, 1=唤醒）
     */
    @Column(name = "power_status")
    private Integer powerStatus;

    /**
     * 亮度（0-255）
     */
    private Integer brightness;

    /**
     * 色温（2000-10000）
     */
    private Integer colortemp;

    /**
     * 音量（0-15）
     */
    private Integer volume;

    /**
     * 信号源（hdmi/dvi）
     */
    @Column(name = "input_mode", length = 64)
    private String inputMode;

    /**
     * 语言设置
     */
    @Column(length = 64)
    private String language;

    /**
     * 地区设置
     */
    @Column(length = 64)
    private String country;

    /**
     * 时区ID
     */
    @Column(name = "timezone_id", length = 64)
    private String timezoneId;

    /**
     * 时区偏移
     */
    private Float timezone;

    /**
     * 是否自动同步时间（0=否, 1=是）
     */
    @Column(name = "is_auto_time")
    private Integer isAutoTime;

    /**
     * 当前播放节目名
     */
    @Column(length = 255)
    private String program;

    /**
     * 节目来源类型
     */
    @Column(name = "program_type", length = 64)
    private String programType;

    /**
     * GPS上报间隔（秒）
     */
    @Column(name = "gps_report_interval")
    private Integer gpsReportInterval;

    /**
     * 监控上报间隔（秒）
     */
    @Column(name = "sensor_report_interval")
    private Integer sensorReportInterval;

    /**
     * 内容上报开关（0=关, 1=开）
     */
    @Column(name = "content_report_status")
    private Integer contentReportStatus;

    /**
     * 日志上报开关（on/off）
     */
    @Column(name = "log_report", length = 64)
    private String logReport;

    /**
     * 轮播节目名上报开关（on/off）
     */
    @Column(name = "rotate_program_vsns_report", length = 64)
    private String rotateProgramVsnsReport;

    /**
     * GPS纬度
     */
    private Float lat;

    /**
     * GPS经度
     */
    private Float lng;

    /**
     * 扩展字段（JSON格式）
     */
    @Column(columnDefinition = "TEXT")
    private String extra;

    /**
     * 创建时间
     */
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // 构造函数
    public Terminal() {}

    public Terminal(String deviceName, String password) {
        this.deviceName = deviceName;
        this.password = password;
        this.status = TerminalStatus.OFFLINE;
    }

    // Getter和Setter
    public Integer getSerialNo() {
        return serialNo;
    }

    public void setSerialNo(Integer serialNo) {
        this.serialNo = serialNo;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getAccountName() {
        return accountName;
    }

    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }

    public TerminalGroup getTerminalGroup() {
        return terminalGroup;
    }

    public void setTerminalGroup(TerminalGroup terminalGroup) {
        this.terminalGroup = terminalGroup;
    }

    public String getLedDescription() {
        return ledDescription;
    }

    public void setLedDescription(String ledDescription) {
        this.ledDescription = ledDescription;
    }

    public LocalDateTime getLastHeartbeat() {
        return lastHeartbeat;
    }

    public void setLastHeartbeat(LocalDateTime lastHeartbeat) {
        this.lastHeartbeat = lastHeartbeat;
    }

    public TerminalStatus getStatus() {
        return status;
    }

    public void setStatus(TerminalStatus status) {
        this.status = status;
    }

    public Integer getPowerStatus() {
        return powerStatus;
    }

    public void setPowerStatus(Integer powerStatus) {
        this.powerStatus = powerStatus;
    }

    public Integer getBrightness() {
        return brightness;
    }

    public void setBrightness(Integer brightness) {
        this.brightness = brightness;
    }

    public Integer getColortemp() {
        return colortemp;
    }

    public void setColortemp(Integer colortemp) {
        this.colortemp = colortemp;
    }

    public Integer getVolume() {
        return volume;
    }

    public void setVolume(Integer volume) {
        this.volume = volume;
    }

    public String getInputMode() {
        return inputMode;
    }

    public void setInputMode(String inputMode) {
        this.inputMode = inputMode;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getTimezoneId() {
        return timezoneId;
    }

    public void setTimezoneId(String timezoneId) {
        this.timezoneId = timezoneId;
    }

    public Float getTimezone() {
        return timezone;
    }

    public void setTimezone(Float timezone) {
        this.timezone = timezone;
    }

    public Integer getIsAutoTime() {
        return isAutoTime;
    }

    public void setIsAutoTime(Integer isAutoTime) {
        this.isAutoTime = isAutoTime;
    }

    public String getProgram() {
        return program;
    }

    public void setProgram(String program) {
        this.program = program;
    }

    public String getProgramType() {
        return programType;
    }

    public void setProgramType(String programType) {
        this.programType = programType;
    }

    public Integer getGpsReportInterval() {
        return gpsReportInterval;
    }

    public void setGpsReportInterval(Integer gpsReportInterval) {
        this.gpsReportInterval = gpsReportInterval;
    }

    public Integer getSensorReportInterval() {
        return sensorReportInterval;
    }

    public void setSensorReportInterval(Integer sensorReportInterval) {
        this.sensorReportInterval = sensorReportInterval;
    }

    public Integer getContentReportStatus() {
        return contentReportStatus;
    }

    public void setContentReportStatus(Integer contentReportStatus) {
        this.contentReportStatus = contentReportStatus;
    }

    public String getLogReport() {
        return logReport;
    }

    public void setLogReport(String logReport) {
        this.logReport = logReport;
    }

    public String getRotateProgramVsnsReport() {
        return rotateProgramVsnsReport;
    }

    public void setRotateProgramVsnsReport(String rotateProgramVsnsReport) {
        this.rotateProgramVsnsReport = rotateProgramVsnsReport;
    }

    public Float getLat() {
        return lat;
    }

    public void setLat(Float lat) {
        this.lat = lat;
    }

    public Float getLng() {
        return lng;
    }

    public void setLng(Float lng) {
        this.lng = lng;
    }

    public String getExtra() {
        return extra;
    }

    public void setExtra(String extra) {
        this.extra = extra;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * 更新心跳时间
     */
    public void updateHeartbeat() {
        this.lastHeartbeat = LocalDateTime.now();
        this.status = TerminalStatus.ONLINE;
    }

    /**
     * 判断是否在线（5分钟内有心跳）
     */
    public boolean isOnline() {
        if (lastHeartbeat == null) {
            return false;
        }
        return lastHeartbeat.plusMinutes(5).isAfter(LocalDateTime.now());
    }
}

