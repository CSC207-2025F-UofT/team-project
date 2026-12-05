package entity;

class ZeroCommission implements CommissionPolicy{
    public Money commissionFor(){
        return Money.ZERO;
    }
}
