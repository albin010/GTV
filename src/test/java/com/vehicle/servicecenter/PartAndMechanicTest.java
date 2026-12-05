package com.vehicle.servicecenter;
import com.vehicle.servicecenter.entity.*;
import com.vehicle.servicecenter.repository.*;
import com.vehicle.servicecenter.service.RegistryService;
import com.vehicle.servicecenter.service.ViewMapper;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PartAndMechanicTest {
 @Test void partCategoryAndUnitArePersistedAndReturned(){
  PartRepository parts=mock(PartRepository.class);MechanicRepository mechanics=mock(MechanicRepository.class);
  CustomerRepository customers=mock(CustomerRepository.class);VehicleRepository vehicles=mock(VehicleRepository.class);ViewMapper mapper=new ViewMapper(mock(JobComplaintRepository.class),mock(JobCardItemRepository.class),mock(InvoiceItemRepository.class));
  RegistryService service=new RegistryService(customers,vehicles,mechanics,parts,mapper);
  when(parts.save(any())).thenAnswer(call->call.getArgument(0));
  Api.PartView result=service.createPart(new Api.PartInput("oil-1","Engine Oil","Lubricants","litre","5W-30 oil",new BigDecimal("12.50"),true));
  assertEquals("Lubricants",result.category());assertEquals("litre",result.unit());
  var captor=org.mockito.ArgumentCaptor.forClass(Part.class);verify(parts).save(captor.capture());
  assertEquals("Lubricants",captor.getValue().category);assertEquals("litre",captor.getValue().unit);
 }
 @Test void mechanicsListExcludesInactiveRecords(){
  PartRepository parts=mock(PartRepository.class);MechanicRepository mechanics=mock(MechanicRepository.class);
  ViewMapper mapper=new ViewMapper(mock(JobComplaintRepository.class),mock(JobCardItemRepository.class),mock(InvoiceItemRepository.class));
  RegistryService service=new RegistryService(mock(CustomerRepository.class),mock(VehicleRepository.class),mechanics,parts,mapper);
  Mechanic active=new Mechanic();active.name="Active";active.active=true;Mechanic inactive=new Mechanic();inactive.name="Inactive";inactive.active=false;
  when(mechanics.findAll()).thenReturn(List.of(active,inactive));
  assertEquals(List.of("Active"),service.mechanics().stream().map(Api.MechanicView::name).toList());
 }
}
