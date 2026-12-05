package com.vehicle.servicecenter;
import com.vehicle.servicecenter.security.JwtService;
import com.vehicle.servicecenter.service.AuthService;
import com.vehicle.servicecenter.service.ApiException;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthServiceTest {
 @Test void registrationForcesFrontDeskRoleAndAllowsOnlyInitialAccount(){
  UserRepository users=mock(UserRepository.class);PasswordEncoder encoder=mock(PasswordEncoder.class);JwtService jwt=mock(JwtService.class);
  AuthService service=new AuthService(users,encoder,jwt,true);
  when(users.count()).thenReturn(0L);when(users.existsByUsername("desk")).thenReturn(false);
  when(encoder.encode("a-strong-password")).thenReturn("bcrypt-hash");
  when(users.save(any())).thenAnswer(call->call.getArgument(0));
  User result=service.register(new Api.Register("desk","a-strong-password","Front Desk"));
  assertEquals("FRONT_DESK",result.role);assertEquals("bcrypt-hash",result.passwordHash);
  when(users.count()).thenReturn(1L);
  assertEquals(403,assertThrows(ApiException.class,()->service.register(new Api.Register("other","a-strong-password","Other"))).status.value());
 }
 @Test void registrationIsDisabledUnlessExplicitlyEnabled(){
  AuthService service=new AuthService(mock(UserRepository.class),mock(PasswordEncoder.class),mock(JwtService.class),false);
  assertEquals(403,assertThrows(ApiException.class,()->service.register(new Api.Register("desk","a-strong-password","Desk"))).status.value());
 }
}
