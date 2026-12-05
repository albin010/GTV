package com.vehicle.servicecenter;
import com.vehicle.servicecenter.entity.*;
import com.vehicle.servicecenter.repository.*;
import com.vehicle.servicecenter.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class JobCardServiceTest {
 private JobCardRepository jobs;private VehicleRepository vehicles;private MechanicRepository mechanics;private UserRepository users;
 private JobComplaintRepository complaints;private JobCardItemRepository items;private JobStatusHistoryRepository history;
 private PartRepository parts;private InvoiceRepository invoices;private ViewMapper mapper;private JobCardService service;private UUID jobId;private User user;
 @BeforeEach void setup(){
  jobs=mock(JobCardRepository.class);vehicles=mock(VehicleRepository.class);mechanics=mock(MechanicRepository.class);users=mock(UserRepository.class);
  complaints=mock(JobComplaintRepository.class);items=mock(JobCardItemRepository.class);history=mock(JobStatusHistoryRepository.class);parts=mock(PartRepository.class);invoices=mock(InvoiceRepository.class);mapper=mock(ViewMapper.class);
  service=new JobCardService(jobs,vehicles,mechanics,users,complaints,items,history,parts,invoices,mapper);jobId=UUID.randomUUID();user=new User();user.username="desk";
  when(users.findByUsername("desk")).thenReturn(Optional.of(user));
 }
 @Test void createsInitialStatusAndHistoryEntry(){
  Vehicle vehicle=new Vehicle();when(vehicles.findById(any())).thenReturn(Optional.of(vehicle));
  when(jobs.save(any())).thenAnswer(call->call.getArgument(0));when(history.save(any())).thenAnswer(call->call.getArgument(0));
  Api.JobCreate input=new Api.JobCreate(UUID.randomUUID(),null,"Engine noise",null,null,"opened");
  service.create(input,"desk");
  var jobCaptor=org.mockito.ArgumentCaptor.forClass(JobCard.class);
  verify(jobs).save(jobCaptor.capture());assertEquals(Status.RECEIVED,jobCaptor.getValue().status);assertSame(user,jobCaptor.getValue().createdBy);
  var historyCaptor=org.mockito.ArgumentCaptor.forClass(JobStatusHistory.class);verify(history).save(historyCaptor.capture());
  assertNull(historyCaptor.getValue().oldStatus);assertEquals(Status.RECEIVED,historyCaptor.getValue().newStatus);
  assertEquals("opened",historyCaptor.getValue().remarks);assertSame(user,historyCaptor.getValue().user);
 }
 @Test void rejectsSkippedTransitionAndPermitsExactlyNextStatus(){
  JobCard job=new JobCard();job.status=Status.RECEIVED;when(jobs.findByIdForUpdate(jobId)).thenReturn(Optional.of(job));
  assertEquals(409,assertThrows(ApiException.class,()->service.changeStatus(jobId,new Api.StatusChange(Status.IN_PROGRESS,"skip"),"desk")).status.value());
  assertEquals(Status.RECEIVED,job.status);verify(history,never()).save(any());
  service.changeStatus(jobId,new Api.StatusChange(Status.DIAGNOSING,"started"),"desk");
  assertEquals(Status.DIAGNOSING,job.status);verify(history).save(any(JobStatusHistory.class));
 }
 @Test void rejectsZeroQuantityBeforeAccessingPart(){
  assertEquals(400,assertThrows(ApiException.class,()->service.addItem(jobId,new Api.ItemInput(Api.JobCardItemType.PART,UUID.randomUUID(),null,0,null))).status.value());
  verify(jobs,never()).findByIdForUpdate(any());verify(parts,never()).findById(any());
 }
 @Test void vehicleHistoryIncludesJobDateMechanicInvoiceAndDeliveryStatus(){
  Vehicle vehicle=new Vehicle();when(vehicles.findById(jobId)).thenReturn(Optional.of(vehicle));
  JobCard job=new JobCard();job.id=UUID.randomUUID();job.jobNumber="JC-123";job.createdAt=java.time.Instant.parse("2026-01-02T03:04:05Z");job.status=Status.DELIVERED;
  Mechanic mechanic=new Mechanic();mechanic.name="A. Mechanic";job.mechanic=mechanic;
  when(jobs.findByVehicleIdOrderByCreatedAtDesc(jobId)).thenReturn(List.of(job));
  Invoice invoice=new Invoice();invoice.total=new java.math.BigDecimal("42.50");when(invoices.findByJobCardId(job.id)).thenReturn(Optional.of(invoice));
  when(complaints.findByJobCardIdOrderByCreatedAt(job.id)).thenReturn(List.of());
  var result=service.serviceHistory(jobId).get(0);
  assertEquals("JC-123",result.jobNumber());assertEquals(job.createdAt,result.serviceDate());
  assertEquals("A. Mechanic",result.mechanicName());assertEquals(new java.math.BigDecimal("42.50"),result.finalBill());
  assertEquals(Status.DELIVERED,result.deliveryStatus());assertTrue(result.complaints().isEmpty());
 }
}
