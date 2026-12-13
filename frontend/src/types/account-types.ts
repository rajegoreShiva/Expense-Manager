// 1. Runtime object (acts like a Java enum)
export const AccountType = {
	CASH: "CASH",
	BANK: "BANK",
	SAVINGS: "SAVINGS",
	CREDIT_CARD: "CREDIT_CARD",
	WALLET: "WALLET",
} as const;

// 2. TypeScript type (inferred from the runtime object)
export type AccountType = (typeof AccountType)[keyof typeof AccountType];

// 3. Helper array for dropdowns or other UI elements
export const AccountTypeOptions: AccountType[] = Object.values(AccountType);