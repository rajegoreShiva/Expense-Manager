import type { AccountType } from "./account-types";

export interface Account {
	id: string;
	name: string;
	type: AccountType;
	currency: string;
	balance: string;
	active: boolean;
	readonly createdAt: string;
	updatedAt: string | null;
}
