package course.examples.cinepople.fragment.tickets;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import course.examples.cinepople.R;
import course.examples.cinepople.activity.auth.LoginActivity;
import course.examples.cinepople.activity.auth.signup.CreateAccountActivity;
import course.examples.cinepople.adapter.BookingAdapter;
import course.examples.cinepople.domain.Booking;
import course.examples.cinepople.utility.SessionManager;
import course.examples.cinepople.viewmodel.BookingViewModel;
import course.examples.cinepople.activity.ticket.TicketDetailActivity;

public class TicketsFragment extends Fragment implements BookingAdapter.OnTicketClickListener {

    private static final String TAG = "TicketsFragment";

    private View loggedInView;
    private View loggedOutView;
    private RecyclerView recyclerPaid, recyclerUnpaid;
    private Button btnLogin, btnSignUp;

    private BookingViewModel viewModel;
    private BookingAdapter paidAdapter;
    private BookingAdapter unpaidAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_main_tickets, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupRecyclerViews();
        setupAuthButtons();

        viewModel = new ViewModelProvider(this).get(BookingViewModel.class);
        observeViewModel();
    }

    @Override
    public void onResume() {
        super.onResume();
        checkLoginAndLoadData();
    }

    private void initViews(View view) {
        loggedInView = view.findViewById(R.id.logged_in_view);
        loggedOutView = view.findViewById(R.id.logged_out_view);

        recyclerPaid = view.findViewById(R.id.recycler_paid_tickets);
        recyclerUnpaid = view.findViewById(R.id.recycler_unpaid_tickets);

        btnLogin = view.findViewById(R.id.btn_go_to_login);
        btnSignUp = view.findViewById(R.id.btn_go_to_signup);
    }

    private void setupRecyclerViews() {
        // 🟢 2. Khởi tạo adapter và truyền THIS (Fragment) làm Listener
        paidAdapter = new BookingAdapter(getContext(), new ArrayList<>(), this);
        recyclerPaid.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerPaid.setAdapter(paidAdapter);
        recyclerPaid.setNestedScrollingEnabled(false);

        unpaidAdapter = new BookingAdapter(getContext(), new ArrayList<>(), this);
        recyclerUnpaid.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerUnpaid.setAdapter(unpaidAdapter);
        recyclerUnpaid.setNestedScrollingEnabled(false);
    }

    private void setupAuthButtons() {
        btnLogin.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            startActivity(intent);
        });

        btnSignUp.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), CreateAccountActivity.class);
            startActivity(intent);
        });
    }

    private void checkLoginAndLoadData() {
        String userId = SessionManager.getUserId(requireContext());

        if (userId != null && !userId.isEmpty()) {
            loggedInView.setVisibility(View.VISIBLE);
            loggedOutView.setVisibility(View.GONE);

            Log.d(TAG, "User logged in. Loading tickets...");
            viewModel.loadBookingHistory();
        } else {
            loggedInView.setVisibility(View.GONE);
            loggedOutView.setVisibility(View.VISIBLE);
        }
    }

    private void observeViewModel() {
        viewModel.getBookings().observe(getViewLifecycleOwner(), fullList -> {
            if (fullList != null) {
                filterAndDisplayTickets(fullList);
            }
        });

        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Log.e(TAG, "Error loading tickets: " + error);
            }
        });
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
        });
    }

    private void filterAndDisplayTickets(List<Booking> fullList) {
        List<Booking> paidList = new ArrayList<>();
        List<Booking> unpaidList = new ArrayList<>();

        for (Booking booking : fullList) {

            String status = booking.getStatus() != null ? booking.getStatus().toLowerCase() : "";

            if (status.equals("confirmed") || status.equals("success") || status.equals("paid")) {
                paidList.add(booking);
            } else {
                unpaidList.add(booking);
            }
        }

        paidAdapter.setBookingList(paidList);
        unpaidAdapter.setBookingList(unpaidList);

        Log.d(TAG, "Loaded: " + paidList.size() + " paid, " + unpaidList.size() + " unpaid tickets.");
    }
    @Override
    public void onTicketClick(Booking booking) {
        Log.d(TAG, "Ticket clicked. Navigating to detail for ID: " + booking.getId());

        Intent intent = new Intent(requireContext(), TicketDetailActivity.class);

        intent.putExtra("BOOKING_OBJECT", booking);

        startActivity(intent);
    }
}