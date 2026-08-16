package com.pushpendra.expensemanager.presentation.cli;
import com.pushpendra.expensemanager.application.dto.UserDto; import java.util.Optional;
public final class ConsoleSession { private UserDto user; public void start(UserDto value){user=value;} public void clear(){user=null;} public Optional<UserDto> user(){return Optional.ofNullable(user);} public boolean authenticated(){return user!=null;} }
