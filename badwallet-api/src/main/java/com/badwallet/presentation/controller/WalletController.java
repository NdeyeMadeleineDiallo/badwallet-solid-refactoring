package com.badwallet.presentation.controller;

import com.badwallet.application.command.CreateWalletCommand;
import com.badwallet.application.port.in.CreateWalletUseCase;
import com.badwallet.domain.model.Wallet;
import com.badwallet.presentation.request.CreateWalletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/wallets")
public class WalletController {

    private final CreateWalletUseCase createWalletUseCase;

    public WalletController(
            CreateWalletUseCase createWalletUseCase
    ) {
        this.createWalletUseCase = createWalletUseCase;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createWallet(
            @RequestBody CreateWalletRequest request
    ) {
        CreateWalletCommand command =
                new CreateWalletCommand(
                        request.email(),
                        request.phoneNumber(),
                        request.initialBalance(),
                        request.code(),
                        request.currency()
                );

        Wallet wallet =
                createWalletUseCase.createWallet(command);

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put("id", wallet.getId());
        response.put("code", wallet.getCode());
        response.put("currency", wallet.getCurrency());
        response.put("balance", wallet.getBalance());
        response.put(
                "ownerPhone",
                wallet.getOwner().getPhoneNumber()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}