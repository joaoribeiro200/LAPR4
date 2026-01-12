package com.shodrone.customermanagement.application;

/*
 * Copyright (c) 2013-2024 the original author or authors.
 *
 * MIT License
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

import com.shodrone.customermanagement.DTO.RegisterCustomerDTO;
import com.shodrone.customermanagement.domain.Customer;

/**
 * Use Case interface for registering a new Customer and their initial representative.
 *
 */
public interface RegisterCustomerUseCase {

    /**
     * Registers a new customer and automatically creates a SystemUser and
     * CustomerRepresentative for them.
     *
     * @param customerDTO The data transfer object containing customer and initial representative details.
     * @return The newly created Customer aggregate root.
     * @throws IllegalArgumentException if input data is invalid or entities already exist (customer VAT or representative email).
     * @throws IllegalStateException if required roles or users cannot be found/created by the framework.
     */
    Customer registerCustomer(RegisterCustomerDTO customerDTO);
}
