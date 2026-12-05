package com.vehicle.servicecenter;
import com.vehicle.servicecenter.entity.*;
import com.vehicle.servicecenter.repository.*;
import com.vehicle.servicecenter.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class InvoiceServiceTest {
 private JobCardRepository jobs;private JobCardItemRepository jobItems;private InvoiceRepository invoices;private InvoiceItemRepository invoiceItems;private InvoiceService service;private UUID id;
 @BeforeEach void setup(){jobs=mock(JobCardRepository.class);jobItems=mock(JobCardItemRepository.class);invoices=mock(InvoiceRepository.class);invoiceItems=mock(InvoiceItemRepository.class);id=UUID.randomUUID();service=new InvoiceService(jobs,jobItems,invoices,invoiceItems,mock(ViewMapper.class),new BigDecimal("7.5"));}
 @Test void calculatesPercentTaxAndCopiesImmutableInvoiceItems(){
  JobCard job=new JobCard();job.status=Status.READY;when(jobs.findByIdForUpdate(id)).thenReturn(Optional.of(job));when(invoices.findByJobCardId(id)).thenReturn(Optional.empty());
  JobCardItem line=new JobCardItem();line.itemType=JobCardItem.Type.LABOUR;line.description="Brake inspection";line.quantity=1;line.unitPrice=new BigDecimal("10.01");when(jobItems.findByJobCardId(id)).thenReturn(List.of(line));
  when(invoices.save(any())).thenAnswer(call->call.getArgument(0));
  when(invoiceItems.save(any())).thenAnswer(call->call.getArgument(0));
  var response=service.create(id);
  ArgumentCaptor<Invoice> invoiceCaptor=ArgumentCaptor.forClass(Invoice.class);verify(invoices).save(invoiceCaptor.capture());
  assertEquals(new BigDecimal("10.01"),invoiceCaptor.getValue().subtotal);assertEquals(new BigDecimal("7.5"),invoiceCaptor.getValue().taxRate);
  assertEquals(new BigDecimal("0.75"),invoiceCaptor.getValue().taxAmount);assertEquals(new BigDecimal("10.76"),invoiceCaptor.getValue().total);
  assertEquals(1,response.items().size());assertEquals("Brake inspection",response.items().get(0).description());
  ArgumentCaptor<InvoiceItem> itemCaptor=ArgumentCaptor.forClass(InvoiceItem.class);verify(invoiceItems).save(itemCaptor.capture());
  assertEquals("Brake inspection",itemCaptor.getValue().description);assertEquals(new BigDecimal("10.01"),itemCaptor.getValue().lineTotal);
 }
 @Test void allowsInvoiceFromDeliveredButNotInProgress(){
  JobCard job=new JobCard();job.status=Status.IN_PROGRESS;when(jobs.findByIdForUpdate(id)).thenReturn(Optional.of(job));
  assertEquals(409,assertThrows(ApiException.class,()->service.create(id)).status.value());
  job.status=Status.DELIVERED;when(invoices.findByJobCardId(id)).thenReturn(Optional.of(new Invoice()));
  assertEquals(409,assertThrows(ApiException.class,()->service.create(id)).status.value());
 }
 @Test void preventsDuplicateInvoice(){
  JobCard job=new JobCard();job.status=Status.READY;when(jobs.findByIdForUpdate(id)).thenReturn(Optional.of(job));when(invoices.findByJobCardId(id)).thenReturn(Optional.of(new Invoice()));
  assertEquals(409,assertThrows(ApiException.class,()->service.create(id)).status.value());verify(jobItems,never()).findByJobCardId(id);
 }
}
