package com.badwallet.infrastructure.adapter.payment;

import com.badwallet.application.port.out.ExternalPaymentPort;
import com.badwallet.application.strategy.ExternalPaymentResult;
import com.badwallet.domain.exception.ExternalPaymentException;
import com.badwallet.infrastructure.client.PaymentServiceFeignClient;
import com.badwallet.infrastructure.client.PaymentServiceRequest;
import com.badwallet.infrastructure.client.PaymentServiceResponse;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class FeignExternalPaymentAdapter
        implements ExternalPaymentPort {

    private final PaymentServiceFeignClient paymentServiceFeignClient;

    public FeignExternalPaymentAdapter(
            PaymentServiceFeignClient paymentServiceFeignClient
    ) {
        this.paymentServiceFeignClient =
                paymentServiceFeignClient;
    }

    @Override
    public ExternalPaymentResult pay(
            String serviceName,
            String phoneNumber,
            BigDecimal amount
    ) {
        PaymentServiceRequest request =
                new PaymentServiceRequest(
                        serviceName,
                        phoneNumber,
                        amount
                );

        try {
            PaymentServiceResponse response =
                    paymentServiceFeignClient.pay(request);

            if (response == null) {
                throw new ExternalPaymentException(
                        "Le service de paiement n'a retourné aucune réponse."
                );
            }

            if (!response.isSuccessful()) {
                return ExternalPaymentResult.failure(
                        response.message() != null
                                ? response.message()
                                : "Le paiement externe a échoué."
                );
            }

            String rawResponse = """
                    {
                      "status": "%s",
                      "message": "%s",
                      "paymentReference": "%s"
                    }
                    """.formatted(
                    response.status(),
                    sanitize(response.message()),
                    sanitize(response.paymentReference())
            );

            return ExternalPaymentResult.success(
                    response.paymentReference(),
                    rawResponse
            );

        } catch (ExternalPaymentException exception) {
            throw exception;

        } catch (Exception exception) {
            throw new ExternalPaymentException(
                    "Communication impossible avec payment-service : "
                            + exception.getMessage(),
                    exception
            );
        }
    }

    private String sanitize(String value) {
        if (value == null) {
            return "";
        }

        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"");
    }
}