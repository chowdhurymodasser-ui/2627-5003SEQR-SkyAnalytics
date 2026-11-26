
package model;

import java.time.LocalDate;

public class AccidentRecord {

	public AccidentRecord(String eventId, String investigationType, String accidentNumber, LocalDate eventDate,
			String location, String country, String latitude, String longitude, String airportCode, String airportName,
			String injurySeverity, String aircraftDamage, String aircraftCategory, String registrationNumber,
			String make, String model, String amateurBuilt, Integer numberOfEngines, String engineType,
			String farDescription, String schedule, String purposeOfFlight, String airCarrier,
			Integer totalFatalInjuries, Integer totalSeriousInjuries, Integer totalMinorInjuries,
			Integer totalUninjured, String weatherCondition, String broadPhaseOfFlight, String reportStatus,
			LocalDate publicationDate) {
		super();
		this.eventId = eventId;
		this.investigationType = investigationType;
		this.accidentNumber = accidentNumber;
		this.eventDate = eventDate;
		this.location = location;
		this.country = country;
		this.latitude = latitude;
		this.longitude = longitude;
		this.airportCode = airportCode;
		this.airportName = airportName;
		this.injurySeverity = injurySeverity;
		this.aircraftDamage = aircraftDamage;
		this.aircraftCategory = aircraftCategory;
		this.registrationNumber = registrationNumber;
		this.make = make;
		this.model = model;
		this.amateurBuilt = amateurBuilt;
		this.numberOfEngines = numberOfEngines;
		this.engineType = engineType;
		this.farDescription = farDescription;
		this.schedule = schedule;
		this.purposeOfFlight = purposeOfFlight;
		this.airCarrier = airCarrier;
		this.totalFatalInjuries = totalFatalInjuries;
		this.totalSeriousInjuries = totalSeriousInjuries;
		this.totalMinorInjuries = totalMinorInjuries;
		this.totalUninjured = totalUninjured;
		this.weatherCondition = weatherCondition;
		this.broadPhaseOfFlight = broadPhaseOfFlight;
		this.reportStatus = reportStatus;
		this.publicationDate = publicationDate;
	}

	public String getEventId() {
		return eventId;
	}

	public void setEventId(String eventId) {
		this.eventId = eventId;
	}

	public String getInvestigationType() {
		return investigationType;
	}

	public void setInvestigationType(String investigationType) {
		this.investigationType = investigationType;
	}

	public String getAccidentNumber() {
		return accidentNumber;
	}

	public void setAccidentNumber(String accidentNumber) {
		this.accidentNumber = accidentNumber;
	}

	public LocalDate getEventDate() {
		return eventDate;
	}

	public void setEventDate(LocalDate eventDate) {
		this.eventDate = eventDate;
	}

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public String getLatitude() {
		return latitude;
	}

	public void setLatitude(String latitude) {
		this.latitude = latitude;
	}

	public String getLongitude() {
		return longitude;
	}

	public void setLongitude(String longitude) {
		this.longitude = longitude;
	}

	public String getAirportCode() {
		return airportCode;
	}

	public void setAirportCode(String airportCode) {
		this.airportCode = airportCode;
	}

	public String getAirportName() {
		return airportName;
	}

	public void setAirportName(String airportName) {
		this.airportName = airportName;
	}

	public String getInjurySeverity() {
		return injurySeverity;
	}

	public void setInjurySeverity(String injurySeverity) {
		this.injurySeverity = injurySeverity;
	}

	public String getAircraftDamage() {
		return aircraftDamage;
	}

	public void setAircraftDamage(String aircraftDamage) {
		this.aircraftDamage = aircraftDamage;
	}

	public String getAircraftCategory() {
		return aircraftCategory;
	}

	public void setAircraftCategory(String aircraftCategory) {
		this.aircraftCategory = aircraftCategory;
	}

	public String getRegistrationNumber() {
		return registrationNumber;
	}

	public void setRegistrationNumber(String registrationNumber) {
		this.registrationNumber = registrationNumber;
	}

	public String getMake() {
		return make;
	}

	public void setMake(String make) {
		this.make = make;
	}

	public String getModel() {
		return model;
	}

	public void setModel(String model) {
		this.model = model;
	}

	public String getAmateurBuilt() {
		return amateurBuilt;
	}

	public void setAmateurBuilt(String amateurBuilt) {
		this.amateurBuilt = amateurBuilt;
	}

	public Integer getNumberOfEngines() {
		return numberOfEngines;
	}

	public void setNumberOfEngines(Integer numberOfEngines) {
		this.numberOfEngines = numberOfEngines;
	}

	public String getEngineType() {
		return engineType;
	}

	public void setEngineType(String engineType) {
		this.engineType = engineType;
	}

	public String getFarDescription() {
		return farDescription;
	}

	public void setFarDescription(String farDescription) {
		this.farDescription = farDescription;
	}

	public String getSchedule() {
		return schedule;
	}

	public void setSchedule(String schedule) {
		this.schedule = schedule;
	}

	public String getPurposeOfFlight() {
		return purposeOfFlight;
	}

	public void setPurposeOfFlight(String purposeOfFlight) {
		this.purposeOfFlight = purposeOfFlight;
	}

	public String getAirCarrier() {
		return airCarrier;
	}

	public void setAirCarrier(String airCarrier) {
		this.airCarrier = airCarrier;
	}

	public Integer getTotalFatalInjuries() {
		return totalFatalInjuries;
	}

	public void setTotalFatalInjuries(Integer totalFatalInjuries) {
		this.totalFatalInjuries = totalFatalInjuries;
	}

	public Integer getTotalSeriousInjuries() {
		return totalSeriousInjuries;
	}

	public void setTotalSeriousInjuries(Integer totalSeriousInjuries) {
		this.totalSeriousInjuries = totalSeriousInjuries;
	}

	public Integer getTotalMinorInjuries() {
		return totalMinorInjuries;
	}

	public void setTotalMinorInjuries(Integer totalMinorInjuries) {
		this.totalMinorInjuries = totalMinorInjuries;
	}

	public Integer getTotalUninjured() {
		return totalUninjured;
	}

	public void setTotalUninjured(Integer totalUninjured) {
		this.totalUninjured = totalUninjured;
	}

	public String getWeatherCondition() {
		return weatherCondition;
	}

	public void setWeatherCondition(String weatherCondition) {
		this.weatherCondition = weatherCondition;
	}

	public String getBroadPhaseOfFlight() {
		return broadPhaseOfFlight;
	}

	public void setBroadPhaseOfFlight(String broadPhaseOfFlight) {
		this.broadPhaseOfFlight = broadPhaseOfFlight;
	}

	public String getReportStatus() {
		return reportStatus;
	}

	public void setReportStatus(String reportStatus) {
		this.reportStatus = reportStatus;
	}

	public LocalDate getPublicationDate() {
		return publicationDate;
	}

	public void setPublicationDate(LocalDate publicationDate) {
		this.publicationDate = publicationDate;
	}

	private String eventId;
	private String investigationType;
	private String accidentNumber;
	private LocalDate eventDate;
	private String location;
	private String country;
	private String latitude;
	private String longitude;
	private String airportCode;
	private String airportName;
	private String injurySeverity;
	private String aircraftDamage;
	private String aircraftCategory;
	private String registrationNumber;
	private String make;
	private String model;
	private String amateurBuilt;
	private Integer numberOfEngines;
	private String engineType;
	private String farDescription;
	private String schedule;
	private String purposeOfFlight;
	private String airCarrier;
	private Integer totalFatalInjuries;
	private Integer totalSeriousInjuries;
	private Integer totalMinorInjuries;
	private Integer totalUninjured;
	private String weatherCondition;
	private String broadPhaseOfFlight;
	private String reportStatus;
	private LocalDate publicationDate;

}
