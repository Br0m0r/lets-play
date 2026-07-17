package com.mfoteino.letsplay.web;

import java.net.URI;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.mfoteino.letsplay.user.DuplicateEmailException;
import com.mfoteino.letsplay.user.UserNotFoundException;
import com.mfoteino.letsplay.user.UserDeletionConflictException;
import com.mfoteino.letsplay.product.ProductNotFoundException;
import com.mfoteino.letsplay.auth.InvalidCredentialsException;

@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

	private static final URI ABOUT_BLANK = URI.create("about:blank");

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException exception,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		var problem = ProblemDetail.forStatusAndDetail(status, "Request validation failed");
		problem.setType(ABOUT_BLANK);
		problem.setTitle("Invalid request");
		problem.setProperty("errors", fieldErrors(exception));

		return handleExceptionInternal(exception, problem, headers, status, request);
	}

	@Override
	protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException exception,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		var problem = ProblemDetail.forStatusAndDetail(status, "Request body is malformed or unreadable");
		problem.setType(ABOUT_BLANK);
		problem.setTitle("Malformed request");

		return handleExceptionInternal(exception, problem, headers, status, request);
	}

	@ExceptionHandler(DuplicateEmailException.class)
	protected ResponseEntity<Object> handleDuplicateEmail(DuplicateEmailException exception, WebRequest request) {
		var problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Email is already registered");
		problem.setType(ABOUT_BLANK);
		problem.setTitle("Registration conflict");

		return handleExceptionInternal(exception, problem, new HttpHeaders(), HttpStatus.CONFLICT, request);
	}

	@ExceptionHandler(InvalidCredentialsException.class)
	protected ResponseEntity<Object> handleInvalidCredentials(InvalidCredentialsException exception, WebRequest request) {
		var problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Invalid email or password");
		problem.setType(ABOUT_BLANK);
		problem.setTitle("Authentication failed");

		return handleExceptionInternal(exception, problem, new HttpHeaders(), HttpStatus.UNAUTHORIZED, request);
	}

	@ExceptionHandler(UserNotFoundException.class)
	protected ResponseEntity<Object> handleUserNotFound(UserNotFoundException exception, WebRequest request) {
		var problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "User was not found");
		problem.setType(ABOUT_BLANK);
		problem.setTitle("User not found");

		return handleExceptionInternal(exception, problem, new HttpHeaders(), HttpStatus.NOT_FOUND, request);
	}

	@ExceptionHandler(UserDeletionConflictException.class)
	protected ResponseEntity<Object> handleUserDeletionConflict(UserDeletionConflictException exception,
			WebRequest request) {
		var problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
				"User owns Products and cannot be deleted");
		problem.setType(ABOUT_BLANK);
		problem.setTitle("User deletion conflict");

		return handleExceptionInternal(exception, problem, new HttpHeaders(), HttpStatus.CONFLICT, request);
	}

	@ExceptionHandler(ProductNotFoundException.class)
	protected ResponseEntity<Object> handleProductNotFound(ProductNotFoundException exception, WebRequest request) {
		var problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Product was not found");
		problem.setType(ABOUT_BLANK);
		problem.setTitle("Product not found");

		return handleExceptionInternal(exception, problem, new HttpHeaders(), HttpStatus.NOT_FOUND, request);
	}

	private Map<String, String> fieldErrors(MethodArgumentNotValidException exception) {
		return exception.getBindingResult().getFieldErrors().stream()
			.collect(Collectors.toMap(
					fieldError -> fieldError.getField(),
					fieldError -> fieldError.getDefaultMessage() == null ? "is invalid" : fieldError.getDefaultMessage(),
					(first, ignored) -> first,
					TreeMap::new));
	}

}
