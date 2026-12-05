package com.vehicle.servicecenter;
import com.vehicle.servicecenter.entity.*;
import com.vehicle.servicecenter.repository.*;
import com.vehicle.servicecenter.service.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class RegistryServiceTest {
 @Test void vehicleDueSoonUsesNextServiceDueDateWindow(){
  CustomerRepository customers=mock(CustomerRepository.class);VehicleRepository vehicles=mock(VehicleRepository.class);
  MechanicRepository mechanics=mock(MechanicRepository.class);PartRepository parts=mock(PartRepository.class);ViewMapper mapper=mock(ViewMapper.class);
  RegistryService service=new RegistryService(customers,vehicles,mechanics,parts,mapper);
  when(vehicles.dueSoon(any(),any())).thenReturn(List.of(new Vehicle()));
  when(mapper.vehicle(any())).thenReturn(new Api.VehicleView(null,null,null,"ABC",null,null,null,null,null,LocalDate.now()));
  assertEquals(1,service.dueSoon(5).size());
  verify(vehicles).dueSoon(LocalDate.now(),LocalDate.now().plusDays(5));
 }
 @Test void rejectsInvalidCustomerPaging(){
  RegistryService service=new RegistryService(mock(CustomerRepository.class),mock(VehicleRepository.class),mock(MechanicRepository.class),mock(PartRepository.class),mock(ViewMapper.class));
  assertEquals(400,assertThrows(ApiException.class,()->service.customers("Taylor",-1,10)).status.value());
 }
}
