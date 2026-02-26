package com.findyourpeople.auth;

import com.findyourpeople.model.Account;

//Result of auth flow: the account and whether they just created it (vs signed in).

public record AuthResult(Account account, boolean isNewAccount) {}
